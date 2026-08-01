package com.sabrina.gooline.features.orders.presentation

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
class OrdersViewModel @Inject constructor(
    private val repository: OrdersRepository
) : ViewModel() {

    private val _state = MutableStateFlow(OrdersState())
    val state: StateFlow<OrdersState> = _state.asStateFlow()

    init {
        handleIntent(OrdersIntent.LoadCargos)
    }

    fun handleIntent(intent: OrdersIntent) {
        when(intent){
            is OrdersIntent.LoadCargos ->fetchCargos()
            is OrdersIntent.RefreshCargos -> fetchCargos()
        }
    }

    private fun fetchCargos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            try {
                val cargos = repository.getAvailableCargos()
                _state.update { it.copy(isLoading = false, cargos = cargos) }
            } catch (e: Exception) {
                e.printStackTrace()

                _state.update {
                    it.copy(
                        isLoading = false,
                        error = e.localizedMessage ?: "Xatolik yuz berdi"
                    )
                }
            }
        }
    }
}