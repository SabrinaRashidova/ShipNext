package com.sabrina.shipnext.features.active_orders.presentation

import com.sabrina.shipnext.features.orders.domain.model.CargoInfo


data class ActiveOrdersState(
    val isLoading: Boolean = false,
    val activeCargos: List<CargoInfo> = emptyList(),
    val error: String? = null,

    val isReportingIssue: Boolean = false,
    val isIssueReportedSuccess: Boolean = false,
    val issueReportError: String? = null,
    val isUpdatingStatus: Boolean = false
)
