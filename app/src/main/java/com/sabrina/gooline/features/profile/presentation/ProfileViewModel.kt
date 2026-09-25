package com.sabrina.gooline.features.profile.presentation

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import com.sabrina.gooline.features.wallet.domain.repository.WalletRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val ordersRepository: OrdersRepository,
    private val walletRepository: WalletRepository,
    private val supabaseClient: SupabaseClient
) : ViewModel(){

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val decimalFormatter =
        DecimalFormat("#,###", DecimalFormatSymbols().apply { groupingSeparator = ',' })

    fun handleIntent(intent: ProfileIntent){
        when (intent){
            is ProfileIntent.LoadProfileData -> loadProfileData()
            is ProfileIntent.CreateCargo -> createCargo(intent)
            is ProfileIntent.ResetPublishState -> {
                _state.update { it.copy(isCargoPublishedSuccess = false, error = null) }
            }

            ProfileIntent.Logout -> logout()
        }
    }

    private fun loadProfileData(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                val currentUser = supabaseClient.auth.currentUserOrNull()
                val userMetadata = currentUser?.userMetadata

                val fullName= userMetadata?.get("full_name")?.toString()
                    ?.replace("\"","")
                    ?: userMetadata?.get("name")?.toString()?.replace("\"", "")
                    ?: currentUser?.email?.substringBefore("@")
                    ?: "Foydalanuvchi"

                val userRole = userMetadata?.get("role")?.toString()?.replace("\"", "") ?: "Yuk beruvchi"

                val activeCargos = ordersRepository.getActiveCargos()
                val walletResult = walletRepository.fetchWallet()

                val formattedBalance = if (walletResult.isSuccess){
                    decimalFormatter.format(walletResult.getOrThrow().balance)
                } else{
                    "0"
                }
                _state.update {
                    it.copy(
                        isLoading = false,
                        userName = fullName,
                        userRating = 4.9,
                        userRole = userRole,
                        balance = formattedBalance,
                        activeCargoCount = activeCargos.size
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Xatolik yuz berdi"
                    )
                }
            }
        }
    }

    private fun createCargo(intent: ProfileIntent.CreateCargo){
        viewModelScope.launch {
            if (intent.fromLocation.isBlank() || intent.toLocation.isBlank() ){
                _state.update { it.copy(error = "Barcha maydonlarni to'ldiring") }
                return@launch
            }

            _state.update { it.copy(isPublishing = true, error = null) }
            try {
                val currentUser = supabaseClient.auth.currentUserOrNull()
                val userMetadata = currentUser?.userMetadata

                val clientName = userMetadata?.get("full_name")?.toString()?.replace("\"","")
                    ?: userMetadata?.get("name")?.toString()?.replace("\"","")
                    ?: currentUser?.email?.substringBefore("@")
                    ?: "Noma'lum Buyurtmachi"

                val clientPhone = userMetadata?.get("phone")?.toString()?.replace("\"","")
                    ?: currentUser?.phone
                    ?: ""

                ordersRepository.createCargo(
                    fromCity = intent.fromLocation,
                    toCity = intent.toLocation,
                    weight = intent.weight,
                    volume = intent.volume,
                    transportType = intent.transportType,
                    price = intent.price,
                    clientName = clientName,
                    clientPhone = clientPhone
                )

                _state.update {
                    it.copy(
                        isPublishing = false,
                        isCargoPublishedSuccess = true
                    )
                }
                loadProfileData()
            }catch (e: Exception){
                _state.update {
                    it.copy(
                        isPublishing = false,
                        error = e.localizedMessage ?: "Yukni joylashda xatolik"
                    )
                }
            }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                supabaseClient.auth.signOut()
                _state.update { it.copy(isLoggedOut = true) }
            }catch (e: Exception){
                _state.update {
                    it.copy(error = e.localizedMessage ?: "Chiqishda xatolik yuz berdi")
                }
            }
        }
    }
}



























