package com.sabrina.gooline

import com.sabrina.gooline.domain.model.StepState
import com.sabrina.gooline.features.active_orders.presentation.mapStatusToTimelineSteps
import junit.framework.TestCase.assertEquals
import org.junit.Test

class CargoStatusMapperTest {

    @Test
    fun `mapStatusToTimelineSteps when status is accepted sets step1 COMPLETED and step2 PENDING`() {
        val rawStatus = "accepted"
        val result = mapStatusToTimelineSteps(rawStatus)

        assertEquals(StepState.COMPLETED, result.step1State)
        assertEquals(StepState.PENDING, result.step2State)
        assertEquals(StepState.PENDING, result.step3State)
    }

    @Test
    fun `mapStatusToTimelineSteps when status is in_transit sets step2 to ACTIVE`(){
        val rawStatus = "in_transit"
        val result = mapStatusToTimelineSteps(rawStatus)

        assertEquals(StepState.COMPLETED,result.step1State)
        assertEquals(StepState.ACTIVE,result.step2State)
        assertEquals(StepState.PENDING,result.step3State)
    }

    @Test
    fun `mapStatusToTimelineSteps when status is completed sets all steps to COMPLETED`(){
        val rawStatus = "completed"
        val result = mapStatusToTimelineSteps(rawStatus)

        assertEquals(StepState.COMPLETED, result.step1State)
        assertEquals(StepState.COMPLETED, result.step2State)
        assertEquals(StepState.COMPLETED, result.step3State)
    }

    @Test
    fun `mapStatusToTimeLineSteps handles uppercase and whitespace correclty`(){
        val rawStatus = "IN_TRANSIT "
        val result = mapStatusToTimelineSteps(rawStatus)

        assertEquals(StepState.COMPLETED, result.step1State)
        assertEquals(StepState.ACTIVE, result.step2State)
        assertEquals(StepState.PENDING, result.step3State)
    }

    @Test
    fun `mapStatusToTimeLineSteps when status is unknown or empty returns default PENDING states`(){
        val rawStatus = "CANCELLED_BY_CLIENT"
        val result = mapStatusToTimelineSteps(rawStatus)

        assertEquals(StepState.PENDING,result.step1State)
        assertEquals(StepState.PENDING,result.step2State)
        assertEquals(StepState.PENDING,result.step3State)
    }
}


























