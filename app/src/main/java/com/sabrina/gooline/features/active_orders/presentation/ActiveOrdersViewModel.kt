package com.sabrina.gooline.features.active_orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.gooline.features.orders.domain.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveOrdersViewModel @Inject constructor(
    private val repository: OrdersRepository
) : ViewModel(){
    private val _state = MutableStateFlow(ActiveOrdersState())
    val state = _state.asStateFlow()

    fun handleIntent(intent: ActiveOrdersIntent){
        when (intent) {
            is ActiveOrdersIntent.LoadActiveCargos -> fetchActiveCargos()
        }
    }


    private fun fetchActiveCargos(){
        viewModelScope.launch {
            _state.value = ActiveOrdersState(isLoading = true)

            val cargos = repository.getActiveCargos()

            if (cargos.isNotEmpty()) {
                _state.value = ActiveOrdersState(isLoading = false, activeCargos = cargos)
            }else{
                _state.value = ActiveOrdersState(
                    isLoading = false,
                    error = "Hozircha faol yuklar yo'q"
                )
            }
        }
    }
}