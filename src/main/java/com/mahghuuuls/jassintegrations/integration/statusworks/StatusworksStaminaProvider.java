package com.mahghuuuls.jassintegrations.integration.statusworks;

import com.mahghuuuls.jass.api.IContextualStaminaModifierProvider;
import com.mahghuuuls.jass.api.JassApi;
import com.mahghuuuls.jass.api.StaminaContribution;
import com.mahghuuuls.jassintegrations.diagnostic.DebugLog;
import com.mahghuuuls.jassintegrations.integration.stamina.StaminaBonusMapping;
import com.mahghuuuls.jassintegrations.integration.stamina.StaminaBonusTotals;
import com.mahghuuuls.jassintegrations.integration.stamina.StaminaTotalsLog;
import com.mahghuuuls.statusworks.api.ContributionService;
import com.mahghuuuls.statusworks.api.StatusworksApi;
import com.mahghuuuls.statusworks.api.contribution.ContributionGroup;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.UUID;
import java.util.function.Function;

/**
 * The contextual provider {@code jassintegrations:statusworks}. Reads the player's contribution groups from
 * Statusworks each time JASS rebuilds the profile, so Statusworks stays the only owner of the values. A group
 * that is not current counts as nothing. Its settled signal marks the profile dirty again, but a group that only
 * waited can become current without a signal, so {@link StatusworksReads} remembers such a player and the player
 * tick asks JASS for a new profile once a missing group is current. Writes the debug line here, where the complete
 * totals are known, when a player's totals change.
 */
final class StatusworksStaminaProvider implements IContextualStaminaModifierProvider {

    private final StaminaTotalsLog log = new StaminaTotalsLog();
    private final StatusworksReads reads = new StatusworksReads();

    @Override
    public StaminaContribution getContribution(EntityPlayer player) {
        if (player.world.isRemote) {
            return StaminaContribution.EMPTY;
        }
        // A fake player can share its owner's UUID and never joins a world; it must not move the owner's records.
        if (player instanceof FakePlayer) {
            return StaminaBonusMapping.map(StatusworksReads.totals(groups(player)));
        }
        UUID id = player.getUniqueID();
        StaminaBonusTotals totals = reads.read(id, groups(player));
        if (!reads.isIncomplete(id) && log.changed(id, totals)) {
            DebugLog.debug(() -> "Statusworks: " + player.getName() + " stamina bonuses now " + totals);
        }
        return StaminaBonusMapping.map(totals);
    }

    private static Function<String, ContributionGroup> groups(EntityPlayer player) {
        ContributionService contributions = StatusworksApi.contributions();
        return typeId -> contributions.group(player, typeId);
    }

    /** At the start of the tick, because JASS reads the profile at its end. */
    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase == TickEvent.Phase.START && !player.world.isRemote && !(player instanceof FakePlayer)
                && reads.takeRecovered(player.getUniqueID(), groups(player))) {
            JassApi.markModifierCacheDirty(player);
        }
    }

    @SubscribeEvent
    public void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        log.forget(event.player.getUniqueID());
        reads.forget(event.player.getUniqueID());
    }
}
