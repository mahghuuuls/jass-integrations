package com.mahghuuuls.jassintegrations.integration.wings;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightStateTest {

    private final FlightState state = new FlightState();

    private void stopInTheAir() {
        assertEquals(FlightState.Outcome.FLYING, state.flyingTick(true, true));
        assertEquals(FlightState.Outcome.STOPPED, state.flyingTick(false, true));
        assertTrue(state.isSafeFall());
    }

    @Test
    void aFlightEndedByStaminaInTheAirGivesASafeFall() {
        stopInTheAir();
        state.notFlyingTick();
        assertTrue(state.isSafeFall());
        assertFalse(state.isIdle());
        state.endSafeFall();
        assertTrue(state.isIdle());
    }

    @Test
    void aFlightEndedOnTheGroundGivesNone() {
        state.flyingTick(true, false);
        assertEquals(FlightState.Outcome.STOPPED, state.flyingTick(false, false));
        assertTrue(state.isIdle());
    }

    @Test
    void aRefusedStartGivesNoSafeFall() {
        assertEquals(FlightState.Outcome.REFUSED, state.flyingTick(false, true));
        assertTrue(state.isIdle());
    }

    @Test
    void aRefusedStartDuringASafeFallKeepsIt() {
        stopInTheAir();
        state.notFlyingTick();
        assertEquals(FlightState.Outcome.REFUSED, state.flyingTick(false, true));
        assertTrue(state.isSafeFall());
    }

    @Test
    void aNewFlightEndsTheSafeFall() {
        stopInTheAir();
        state.notFlyingTick();
        for (int i = 0; i <= FlightState.TAKEN_BACK_WITHIN_TICKS; i++) {
            assertEquals(FlightState.Outcome.FLYING, state.flyingTick(true, true));
        }
        assertFalse(state.isSafeFall());
        state.notFlyingTick();
        assertTrue(state.isIdle());
    }

    @Test
    void aStartThatTheClientTakesBackKeepsTheSafeFall() {
        stopInTheAir();
        state.notFlyingTick();
        for (int i = 0; i < FlightState.TAKEN_BACK_WITHIN_TICKS; i++) {
            state.flyingTick(true, true);
        }
        state.notFlyingTick();
        assertTrue(state.isSafeFall());
        // The next such start counts its ticks from 0 again.
        state.flyingTick(true, true);
        assertTrue(state.isSafeFall());
    }

    @Test
    void aFlightThePlayerEndsGivesNoSafeFall() {
        state.flyingTick(true, true);
        state.notFlyingTick();
        assertTrue(state.isIdle());
        assertEquals(FlightState.Outcome.REFUSED, state.flyingTick(false, true));
        assertFalse(state.isSafeFall());
    }
}
