package com.sabrina.shipnext.features.active_orders.presentation

import com.sabrina.shipnext.features.active_orders.domain.StepState
import java.util.Locale

data class TimelineStepsState(
    val step1State: StepState,
    val step2State: StepState,
    val step3State: StepState
)

fun mapStatusToTimelineSteps(status: String): TimelineStepsState {
    val cargoStatus = status
        .lowercase(Locale.ROOT)
        .replace("-", "_")
        .replace(" ", "_")
        .trim()

    val step1State = when (cargoStatus) {
        "accepted", "loading", "in_transit", "delivered", "completed" -> StepState.COMPLETED
        else -> StepState.PENDING
    }

    val step2State = when (cargoStatus) {
        "accepted", "loading" -> StepState.PENDING
        "in_transit" -> StepState.ACTIVE
        "delivered", "completed" -> StepState.COMPLETED
        else -> StepState.PENDING
    }

    val step3State = when (cargoStatus) {
        "delivered", "completed" -> StepState.COMPLETED
        else -> StepState.PENDING
    }

    return TimelineStepsState(step1State, step2State, step3State)
}