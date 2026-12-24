package com.sabrina.shipnext.features.active_orders.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sabrina.shipnext.features.active_orders.domain.repository.CargoIssueRepository
import com.sabrina.shipnext.features.orders.domain.repository.OrdersRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActiveOrdersViewModel @Inject constructor(
    private val ordersRepository: OrdersRepository,
    private val cargoIssueRepository: CargoIssueRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ActiveOrdersState())
    val state = _state.asStateFlow()

    fun handleIntent(intent: ActiveOrdersIntent) {
        when (intent) {
            is ActiveOrdersIntent.LoadActiveCargos -> fetchActiveCargos()
            is ActiveOrdersIntent.ReportIssue -> reportIssue(intent.cargoId, intent.reason)
            ActiveOrdersIntent.ResetReportState -> {
                _state.update {
                    it.copy(
                        isIssueReportedSuccess = false,
                        issueReportError = null
                    )
                }
            }

            is ActiveOrdersIntent.AdvanceOrderStatus -> advanceOrderStatus(intent.cargoId,intent.nextStatus)
        }
    }

    private fun advanceOrderStatus(cargoId: String, nextStatus: String){
        viewModelScope.launch {
            _state.update { it.copy(isUpdatingStatus = true) }

            ordersRepository.updateCargoStatus(cargoId = cargoId, newStatus = nextStatus)
                .onSuccess {
                    _state.update { it.copy(isUpdatingStatus = false) }
                }
                .onFailure {error->
                    _state.update {
                        it.copy(
                            isUpdatingStatus = false,
                            issueReportError = error.localizedMessage ?: "Statusni o'zgartirishda xatolik"
                        )
                    }
                }
        }
    }

    private fun fetchActiveCargos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }

            ordersRepository.observeActiveCargosStream()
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
                            activeCargos = cargos,
                            error = if (cargos.isEmpty()) "Hozircha faol yuklar yo'q" else null
                        )
                    }
                }
        }
    }

    private fun reportIssue(cargoId: String, reason: String) {
        viewModelScope.launch {
            _state.update { it.copy(isReportingIssue = true, issueReportError = null) }

            cargoIssueRepository.reportCargoIssue(cargoId = cargoId, reason = reason)
                .onSuccess {
                    _state.update {
                        it.copy(
                            isReportingIssue = false,
                            isIssueReportedSuccess = true
                        )
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isReportingIssue = false,
                            issueReportError = error.localizedMessage ?: "Xatolik yuz berdi"
                        )
                    }
                }
        }
    }
}