package com.sabrina.gooline.features.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val ordersRepository: OrdersRepository
) : ViewModel(){

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    fun handleIntent(intent: ProfileIntent){
        when (intent){
            is ProfileIntent.LoadProfileData -> loadProfileData()
            is ProfileIntent.CreateCargo -> createCargo(intent)
            is ProfileIntent.ResetPublishState -> {
                _state.update { it.copy(isCargoPublishedSuccess = false, error = null) }
            }
        }
    }

    private fun loadProfileData(){
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            try {
                val activeCargos = ordersRepository.getActiveCargos()
                _state.update {
                    it.copy(
                        isLoading = false,
                        userName = "Azamat Karimov",
                        userRating = 4.9,
                        userRole = "Yuk beruvchi",
                        balance = "12,450,000",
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
                ordersRepository.createCargo(
                    fromCity = intent.fromLocation,
                    toCity = intent.toLocation,
                    weight = intent.weight,
                    volume = intent.volume,
                    transportType = intent.transportType,
                    price = intent.price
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
}



























