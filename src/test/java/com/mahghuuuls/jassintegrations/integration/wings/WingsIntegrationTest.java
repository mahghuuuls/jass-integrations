package com.mahghuuuls.jassintegrations.integration.wings;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WingsIntegrationTest {

    @Test
    void theFlightCodeIsFoundInWings() {
        assertEquals(Collections.emptyList(), new WingsIntegration().compatibilityProblems());
    }

    interface OldFlight {
        boolean isFlying();
    }

    @Test
    void anOlderWingsIsNamedOnceWithWhatIsMissing() {
        List<String> problems = WingsIntegration.compatibilityProblems("no.such.Flights", OldFlight.class.getName(),
                "no.such.PlayerSet", "no.such.Apparatuses");
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).startsWith("Wings 1.1.6 or later needed (Flights.get(EntityPlayer), "), problems.get(0));
        assertTrue(!problems.get(0).contains("isFlying()"), problems.get(0));
    }
}
