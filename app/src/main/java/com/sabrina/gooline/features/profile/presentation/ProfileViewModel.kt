package com.sabrina.gooline.features.profile.presentation

import android.icu.text.DecimalFormat
import android.icu.text.DecimalFormatSymbols
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.auth.domain.AuthRepository
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import com.sabrina.gooline.features.profile.domain.model.CreateCargoRequest
import com.sabrina.gooline.features.profile.domain.repository.ProfileRepository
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
    private val profileRepository: ProfileRepository,
    private val authRepository: AuthRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ProfileState(isLoading = true))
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
            _state.update { it.copy(isLoading = true, error = null) }

            profileRepository.getProfileOverview()
                .onSuccess { overview ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            userName = overview.userName,
                            userRating = overview.userRating,
                            userRole = overview.userRole,
                            balance = decimalFormatter.format(overview.balance),
                            myCargoCount = overview.myCargoCount,
                            error = null
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.localizedMessage ?: "Xatolik yuz berdi"
                        )
                    }
                }
        }
    }

    private fun createCargo(intent: ProfileIntent.CreateCargo){
        if (intent.fromLocation.isBlank() || intent.toLocation.isBlank() ){
            _state.update { it.copy(error = "Barcha maydonlarni to'ldiring") }
            return
        }

        viewModelScope.launch {
            val request = CreateCargoRequest(
                fromCity = intent.fromLocation,
                toCity = intent.toLocation,
                weight = intent.weight,
                volume = intent.volume,
                transportType = intent.transportType,
                price = intent.price
            )

            profileRepository.createCargo(request)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isPublishing = false,
                            isCargoPublishedSuccess = true
                        )
                    }
                    loadProfileData()
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isPublishing = false,
                            error = error.localizedMessage ?: "Yukni joylashda xatolik"
                        )
                    }
                }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            authRepository.logout()
                .onSuccess {
                    _state.update { it.copy(isLoggedOut = true, error = null) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            error = error.localizedMessage
                                ?: "Chiqishda xatolik yuz berdi"
                        )
                    }
                }
        }
    }
}



























