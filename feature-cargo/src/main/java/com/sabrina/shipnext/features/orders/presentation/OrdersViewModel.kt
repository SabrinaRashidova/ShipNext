package com.sabrina.shipnext.features.orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OrdersViewModel @Inject constructor(
    private val repository: OrdersRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersState())
    val state: StateFlow<OrdersState> = _state.asStateFlow()

    private var observeJob: Job? = null

    init {
        handleIntent(OrdersIntent.LoadCargos)

        viewModelScope.launch {
            repository.cargoAcceptedEvent.collect { acceptedId ->
                _state.update { currentState ->
                    currentState.copy(
                        cargos = currentState.cargos.filterNot { it.id == acceptedId }
                    )
                }
            }
        }
    }

    fun handleIntent(intent: OrdersIntent) {
        when (intent) {
            is OrdersIntent.LoadCargos -> observeAvailableCargos()
            is OrdersIntent.RefreshCargos -> observeAvailableCargos()
        }
    }

    private fun observeAvailableCargos() {
        observeJob?.cancel()

        _state.update { it.copy(isLoading = true, error = null) }

        observeJob = viewModelScope.launch {
            repository.observeAvailableCargoStream()
                .catch { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            error = error.localizedMessage ?: "Ulanishda xatolik yuz berdi"
                        )
                    }
                }
                .collect { cargos ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            cargos = cargos,
                            error = null
                        )
                    }
                }
        }
    }
}