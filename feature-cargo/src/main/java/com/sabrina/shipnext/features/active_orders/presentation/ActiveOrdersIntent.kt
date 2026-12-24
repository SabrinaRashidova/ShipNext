package com.sabrina.shipnext.features.active_orders.presentation

sealed interface ActiveOrdersIntent {
    object LoadActiveCargos : ActiveOrdersIntent
    data class ReportIssue(val cargoId: String, val reason: String) : ActiveOrdersIntent
    object ResetReportState : ActiveOrdersIntent
    data class AdvanceOrderStatus(val cargoId: String, val nextStatus: String) : ActiveOrdersIntent
}