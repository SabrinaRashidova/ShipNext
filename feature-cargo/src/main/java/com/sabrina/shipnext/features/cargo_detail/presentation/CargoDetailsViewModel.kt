package com.sabrina.shipnext.features.cargo_detail.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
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

            repository.getCargoById(id)
                .onSuccess { cargo ->
                    _state.value = if (cargo != null) {
                        CargoDetailsState(cargo = cargo)
                    } else {
                        CargoDetailsState(error = "Yuk topilmadi")
                    }
                }
                .onFailure { error ->
                    _state.value = CargoDetailsState(
                        error = error.localizedMessage
                            ?: "Could not load cargo details. Please try again."
                    )
                }
        }
    }

    private fun acceptCurrentCargo(){
        val currentCargoId = _state.value.cargo?.id ?: return

        viewModelScope.launch {
            _state.value = _state.value.copy(isAccepting = true, error = null)

            repository.acceptCargo(currentCargoId)
                .onSuccess {
                    _state.value = _state.value.copy(
                        isAccepting = false,
                        isAcceptedSuccess = true
                    )
                }
                .onFailure { error ->
                    _state.value = _state.value.copy(
                        isAccepting = false,
                        error = error.localizedMessage
                            ?: "Could not accept this cargo. Please try again."
                    )
                }
        }
    }
}













