package com.mahghuuuls.jassintegrations.integration.statusworks;

import com.mahghuuuls.jassintegrations.integration.stamina.StaminaBonus;
import com.mahghuuuls.jassintegrations.integration.stamina.StaminaBonusTotals;
import com.mahghuuuls.statusworks.api.contribution.ContributionGroup;
import com.mahghuuuls.statusworks.api.contribution.GroupAvailability;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatusworksReadsTest {

    private static final double EPSILON = 1e-9;
    private static final String MAX = "jassintegrations:max_stamina";

    private final StatusworksReads reads = new StatusworksReads();
    private final UUID player = UUID.randomUUID();

    /** Every type in one state; an available max_stamina group holds 10. */
    private static Function<String, ContributionGroup> all(GroupAvailability state) {
        return id -> state != GroupAvailability.AVAILABLE ? ContributionGroup.of(state)
                : ContributionGroup.available(MAX.equals(id) ? Collections.singletonMap("status", 10.0)
                        : Collections.<String, Double>emptyMap());
    }

    @Test
    void aBonusReadWhileUpdatesWaitIsAskedForAgainWithoutASignal() {
        StaminaBonusTotals waiting = reads.read(player, all(GroupAvailability.PENDING));
        assertEquals(0.0, waiting.get(StaminaBonus.MAX_STAMINA_FLAT), EPSILON);
        assertTrue(reads.isIncomplete(player));
        assertFalse(reads.takeRecovered(player, all(GroupAvailability.PENDING)), "the updates still wait");
        assertTrue(reads.takeRecovered(player, all(GroupAvailability.AVAILABLE)), "JASS must build a new profile");
        assertFalse(reads.takeRecovered(player, all(GroupAvailability.AVAILABLE)), "once is enough");
        StaminaBonusTotals back = reads.read(player, all(GroupAvailability.AVAILABLE));
        assertEquals(10.0, back.get(StaminaBonus.MAX_STAMINA_FLAT), EPSILON);
        assertFalse(reads.isIncomplete(player));
    }

    @Test
    void everyStateButAvailableAndUnavailableIsAskedForAgain() {
        for (GroupAvailability state : GroupAvailability.values()) {
            reads.read(player, all(state));
            boolean current = state == GroupAvailability.AVAILABLE || state == GroupAvailability.UNAVAILABLE;
            assertEquals(!current, reads.isIncomplete(player), state.name());
        }
    }

    /** Every group available, except one that failed for good. */
    private static Function<String, ContributionGroup> withFailedStability() {
        return id -> "jassintegrations:shield_stability".equals(id) ? ContributionGroup.of(GroupAvailability.FAILED)
                : all(GroupAvailability.AVAILABLE).apply(id);
    }

    @Test
    void oneGroupThatIsNotCurrentIsEnoughToAskAgain() {
        StaminaBonusTotals totals = reads.read(player, withFailedStability());
        assertEquals(10.0, totals.get(StaminaBonus.MAX_STAMINA_FLAT), EPSILON, "the current groups still count");
        assertTrue(reads.isIncomplete(player));
        assertFalse(reads.takeRecovered(player, withFailedStability()), "no rebuild while nothing recovered");
        assertTrue(reads.takeRecovered(player, all(GroupAvailability.AVAILABLE)));
    }

    @Test
    void aGroupThatStaysFailedDoesNotHoldBackTheOthers() {
        reads.read(player, all(GroupAvailability.PENDING));
        assertTrue(reads.takeRecovered(player, withFailedStability()), "max_stamina is back");
        StaminaBonusTotals back = reads.read(player, withFailedStability());
        assertEquals(10.0, back.get(StaminaBonus.MAX_STAMINA_FLAT), EPSILON);
        assertFalse(reads.takeRecovered(player, withFailedStability()), "the failed group asks for no more rebuilds");
    }

    @Test
    void aCompleteReadNeedsNoFollowUp() {
        reads.read(player, all(GroupAvailability.PENDING));
        reads.read(player, all(GroupAvailability.AVAILABLE));
        assertFalse(reads.takeRecovered(player, all(GroupAvailability.AVAILABLE)));
    }

    @Test
    void playersAreKeptApartAndCanBeForgotten() {
        UUID other = UUID.randomUUID();
        reads.read(player, all(GroupAvailability.PENDING));
        reads.read(other, all(GroupAvailability.AVAILABLE));
        assertFalse(reads.takeRecovered(other, all(GroupAvailability.AVAILABLE)));
        reads.forget(player);
        assertFalse(reads.isIncomplete(player));
        assertFalse(reads.takeRecovered(player, all(GroupAvailability.AVAILABLE)));
    }
}
