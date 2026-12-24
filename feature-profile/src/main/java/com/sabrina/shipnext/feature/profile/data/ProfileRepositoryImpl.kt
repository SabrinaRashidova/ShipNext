package com.sabrina.shipnext.feature.profile.data

import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
import com.sabrina.shipnext.feature.profile.domain.model.CreateCargoRequest
import com.sabrina.shipnext.feature.profile.domain.model.ProfileOverview
import com.sabrina.shipnext.feature.profile.domain.repository.ProfileRepository
import com.sabrina.shipnext.features.wallet.domain.repository.WalletRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.serialization.json.JsonElement
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class ProfileRepositoryImpl @Inject constructor(
    private val supabaseClient: SupabaseClient,
    private val ordersRepository: OrdersRepository,
    private val walletRepository: WalletRepository
) : ProfileRepository{
    override suspend fun getProfileOverview(): Result<ProfileOverview> = profileResultOf{
        val user = supabaseClient.auth.currentUserOrNull() ?: error("User is not signed in")

        val metadata = user.userMetadata

        val userName = metadata?.get("full_name").asProfileString()
            ?: metadata?.get("name").asProfileString()
            ?:  user.email?.substringBefore("@").orEmpty()
        val userRole = metadata?.get("role").asProfileString()
            ?: "Yuk beruvchi"

        val myCargos = ordersRepository.getMyCargos().getOrThrow()
        val wallet = walletRepository.fetchWallet().getOrThrow()

        ProfileOverview(
            userName = userName,
            userRole = userRole,
            userRating = 4.9,
            balance = wallet.balance.toDouble(),
            myCargoCount = myCargos.size
        )
    }

    override suspend fun createCargo(request: CreateCargoRequest): Result<Unit> = profileResultOf{
        val user = supabaseClient.auth.currentUserOrNull()
            ?: error("User is not signed in")

        val metadata = user.userMetadata

        val clientName = metadata?.get("full_name").asProfileString()
            ?: metadata?.get("name").asProfileString()
            ?: user.email?.substringBefore("@")
            ?: "Noma'lum Buyurtmachi"

        val clientPhone = metadata?.get("phone").asProfileString()
            ?: user.phone
            ?: ""

        ordersRepository.createCargo(
            fromCity = request.fromCity,
            toCity = request.toCity,
            weight = request.weight,
            volume = request.volume,
            transportType = request.transportType,
            price = request.price,
            clientName = clientName,
            clientPhone = clientPhone
        )
    }

}

private fun JsonElement?.asProfileString(): String? =
    this?.toString()
        ?.removeSurrounding("\"")
        ?.takeIf { it.isNotBlank() }

private suspend fun <T> profileResultOf(
    block: suspend () -> T
): Result<T> =
    try {
        Result.success(block())
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (error: Exception) {
        Result.failure(error)
    }