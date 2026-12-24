package com.sabrina.shipnext.features.my_cargos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyCargosViewModel @Inject constructor(private val ordersRepository: OrdersRepository): ViewModel() {
    private val _state = MutableStateFlow(MyCargosState())
    val state: StateFlow<MyCargosState> = _state.asStateFlow()

    init {
        loadMyCargos()
    }

     fun loadMyCargos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            ordersRepository.getMyCargos()
                .onSuccess { cargos ->
                    _state.update {
                        it.copy(isLoading = false, cargos = cargos, error = null)
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.localizedMessage ?: "Could not load your cargos."
                        )
                    }
                }
        }
    }
}