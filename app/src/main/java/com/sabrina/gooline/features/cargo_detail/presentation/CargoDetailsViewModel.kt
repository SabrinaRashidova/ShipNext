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
}