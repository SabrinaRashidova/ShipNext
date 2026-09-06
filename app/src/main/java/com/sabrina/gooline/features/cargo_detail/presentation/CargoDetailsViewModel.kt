package com.sabrina.gooline.features.cargo_detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CargoDetailsViewModel @Inject constructor(
    private val repository: OrdersRepository
) : ViewModel(){

    private val _state = MutableStateFlow(CargoDetailsState())
    val state = _state.asStateFlow()

    fun handleIntent(intent: CargoDetailsIntent){
        when (intent){
            is CargoDetailsIntent.LoadCargoDetails -> fetchCargoDetails(intent.id)
            is CargoDetailsIntent.AcceptCargo -> acceptCurrentCargo()
        }
    }

    private fun fetchCargoDetails(id: String) {
        viewModelScope.launch {
            _state.value = CargoDetailsState(isLoading = true)

            val cargoInfo = repository.getCargoById(id)

            if (cargoInfo != null){
                _state.value = CargoDetailsState(
                    isLoading = false,
                    cargo = cargoInfo
                )
            }else{
                _state.value = CargoDetailsState(
                    isLoading = false,
                    error = "Yuk ma'lumotlarini yuklashda xatolik yuz berdi"
                )
            }
        }
    }

    private fun acceptCurrentCargo(){
        val currentCargoId = _state.value.cargo?.id ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(isAccepting = true, error = null)

            val isSuccess = repository.acceptCargo(currentCargoId)

            if (isSuccess){
                _state.value = _state.value.copy(isAccepting = false, isAcceptedSuccess = true)
            }else{
                _state.value = _state.value.copy(
                    isAccepting = false,
                    error = "Yukni qabul qilishda xatolik yuz berdi. Tarmoqni tekshiring."
                )
            }
        }
    }
}













