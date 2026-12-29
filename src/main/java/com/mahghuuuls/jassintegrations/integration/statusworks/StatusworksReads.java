package com.mahghuuuls.jassintegrations.integration.statusworks;

import com.mahghuuuls.jassintegrations.integration.stamina.StaminaBonusTotals;
import com.mahghuuuls.statusworks.api.contribution.ContributionGroup;
import com.mahghuuuls.statusworks.api.contribution.GroupAvailability;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

/**
 * Reads a player's contribution groups and remembers, per player, the types whose group was not current in the last
 * read. Since Statusworks 1.3.0 a group can wait for held-back updates and become current again with no signal, so
 * someone has to ask again. Server thread only. {@code groups} answers a type id with the player's group.
 */
final class StatusworksReads {

    private final Map<UUID, Set<String>> missing = new HashMap<>();

    /** The totals of the current groups; a group that is not current counts as nothing. */
    static StaminaBonusTotals totals(Function<String, ContributionGroup> groups) {
        return totals(groups, new HashSet<>());
    }

    private static StaminaBonusTotals totals(Function<String, ContributionGroup> groups, Set<String> notCurrent) {
        return StatusworksTypeIds.sum(id -> {
            ContributionGroup group = groups.apply(id);
            if (!isCurrent(group)) {
                notCurrent.add(id);
            }
            return group.isAvailable() ? group.values() : null;
        });
    }

    /** {@link #totals}, remembering the types whose group was not current. */
    StaminaBonusTotals read(UUID player, Function<String, ContributionGroup> groups) {
        Set<String> notCurrent = new HashSet<>();
        StaminaBonusTotals totals = totals(groups, notCurrent);
        if (notCurrent.isEmpty()) {
            missing.remove(player);
        } else {
            missing.put(player, notCurrent);
        }
        return totals;
    }

    /** Whether the player's last read left out a group that was not current. */
    boolean isIncomplete(UUID player) {
        return missing.containsKey(player);
    }

    /**
     * True once, when a group that the last read left out is current again; the player is then forgotten until the
     * next read. One is enough, because another group can stay failed for good.
     */
    boolean takeRecovered(UUID player, Function<String, ContributionGroup> groups) {
        Set<String> types = missing.get(player);
        if (types == null || types.stream().noneMatch(id -> isCurrent(groups.apply(id)))) {
            return false;
        }
        missing.remove(player);
        return true;
    }

    void forget(UUID player) {
        missing.remove(player);
    }

    /**
     * An unavailable group is an answer too: the entity has no group, and one that appears later sends its settled
     * signal. The other states are not named, because the waiting one does not exist in Statusworks 1.2.0.
     */
    private static boolean isCurrent(ContributionGroup group) {
        return group.isAvailable() || group.availability() == GroupAvailability.UNAVAILABLE;
    }
}
