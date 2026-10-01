package com.sabrina.gooline

import com.sabrina.gooline.domain.model.StepState
import com.sabrina.gooline.features.active_orders.presentation.mapStatusToTimelineSteps
import org.junit.Assert.assertEquals
import org.junit.Test

class TimelineStepsStateTest {

    @Test
    fun `mapStatusToTimelineSteps with in_transit returns active step 2`() {
        val inputStatus = "in_transit"

        val result = mapStatusToTimelineSteps(inputStatus)

        assertEquals("Step 1 should be completed when loading is finished", StepState.COMPLETED, result.step1State)
        assertEquals("Step 2 should be active while in transit", StepState.ACTIVE, result.step2State)
        assertEquals("Step 3 should be pending until arrival", StepState.PENDING, result.step3State)
    }

    @Test
    fun `mapStatusToTimelineSteps normalizes hyphens,spaces, and uppercase characters`() {
        val hyphenResult = mapStatusToTimelineSteps("IN-TRANSIT")
        val spaceResult = mapStatusToTimelineSteps("in transit")

        assertEquals(StepState.ACTIVE,hyphenResult.step2State)
        assertEquals(StepState.ACTIVE,spaceResult.step2State)
    }

    @Test
    fun `mapStatusToTimelineSteps with completed or delivered returns all completed`(){
        val completedResult = mapStatusToTimelineSteps("completed")
        val deliveredResult = mapStatusToTimelineSteps("delivered")

        assertEquals(StepState.COMPLETED,completedResult.step1State)
        assertEquals(StepState.COMPLETED,completedResult.step2State)
        assertEquals(StepState.COMPLETED,completedResult.step3State)

        assertEquals(StepState.COMPLETED,deliveredResult.step1State)
        assertEquals(StepState.COMPLETED,deliveredResult.step2State)
        assertEquals(StepState.COMPLETED,deliveredResult.step3State)
    }

    @Test
    fun `mapStatusToTimelineSteps with unknown status defaults to pending`() {
        val result = mapStatusToTimelineSteps("unknown_status_code")

        assertEquals(StepState.PENDING, result.step1State)
        assertEquals(StepState.PENDING, result.step2State)
        assertEquals(StepState.PENDING, result.step3State)
    }
}