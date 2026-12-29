package com.mahghuuuls.jassintegrations.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WingsStartGuardTest {

    @Test
    void aStartIsUndoneOnlyWhenTheServerChargesAndThePlayerCannotSpend() {
        assertTrue(WingsStartGuard.refuse(true, true, false));
        assertFalse(WingsStartGuard.refuse(false, true, false));
        assertFalse(WingsStartGuard.refuse(true, false, false));
        assertFalse(WingsStartGuard.refuse(true, true, true));
    }

    @Test
    void theServerIsToldOnceAfterAStartWasTakenBack() {
        WingsStartGuard.Confirmation confirmation = new WingsStartGuard.Confirmation();
        assertFalse(confirmation.notFlyingTick());
        confirmation.startTakenBack();
        for (int i = 1; i < WingsStartGuard.Confirmation.AFTER_TICKS; i++) {
            assertFalse(confirmation.notFlyingTick());
        }
        assertTrue(confirmation.notFlyingTick());
        assertFalse(confirmation.notFlyingTick());
    }

    @Test
    void aFlightThatGoesOnIsNotTakenBackLater() {
        WingsStartGuard.Confirmation confirmation = new WingsStartGuard.Confirmation();
        confirmation.startTakenBack();
        confirmation.flying();
        for (int i = 0; i < 5; i++) {
            assertFalse(confirmation.notFlyingTick());
        }
    }
}
