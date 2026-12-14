package com.aleft.app.core.common.flight

import com.aleft.app.core.common.model.FlightEvent
import com.aleft.app.core.common.model.FlightState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlightStateMachineTest {

    @Test
    fun `full happy path from idle to completed`() {
        val sm = FlightStateMachine()
        assertTrue(sm.dispatch(FlightEvent.StartPlanning))
        assertTrue(sm.dispatch(FlightEvent.Board))
        assertTrue(sm.dispatch(FlightEvent.Takeoff))
        assertTrue(sm.dispatch(FlightEvent.ReachCruise))
        assertEquals(FlightState.Cruising, sm.state.value)
        assertTrue(sm.dispatch(FlightEvent.Land))
        assertTrue(sm.dispatch(FlightEvent.Complete))
        assertEquals(FlightState.Completed, sm.state.value)
    }

    @Test
    fun `pause and resume returns to cruising`() {
        val sm = FlightStateMachine(FlightState.Cruising)
        assertTrue(sm.dispatch(FlightEvent.Pause))
        assertEquals(FlightState.Paused, sm.state.value)
        assertTrue(sm.dispatch(FlightEvent.Resume))
        assertEquals(FlightState.Cruising, sm.state.value)
    }

    @Test
    fun `illegal transition is rejected`() {
        val sm = FlightStateMachine(FlightState.Idle)
        assertFalse(sm.dispatch(FlightEvent.Takeoff))
        assertEquals(FlightState.Idle, sm.state.value)
    }

    @Test
    fun `abandon is allowed from active state`() {
        val sm = FlightStateMachine(FlightState.Cruising)
        assertTrue(sm.dispatch(FlightEvent.Abandon))
        assertEquals(FlightState.Abandoned, sm.state.value)
    }

    @Test
    fun `reset only from terminal states`() {
        val sm = FlightStateMachine(FlightState.Completed)
        assertTrue(sm.dispatch(FlightEvent.Reset))
        assertEquals(FlightState.Idle, sm.state.value)

        val active = FlightStateMachine(FlightState.Cruising)
        assertFalse(active.dispatch(FlightEvent.Reset))
    }
}
