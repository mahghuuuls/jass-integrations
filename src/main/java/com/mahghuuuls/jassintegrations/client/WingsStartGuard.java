package com.mahghuuuls.jassintegrations.client;

import com.mahghuuuls.jass.api.client.ClientStaminaApi;
import com.mahghuuuls.jass.api.client.ClientStaminaSnapshot;
import com.mahghuuuls.jassintegrations.diagnostic.DebugLog;
import com.mahghuuuls.jassintegrations.network.ServerFlightCost;
import me.paulf.wings.server.flight.Flight;
import me.paulf.wings.server.flight.Flights;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * At 0 stamina the Fly key gives no lift. Wings starts a flight in the player's own game before the
 * server can refuse it, so with a slow connection each key press would lift the player for a moment.
 * This guard undoes such a start at the beginning of the client tick; Wings moves the player at the
 * end of it. The server still gets the start and refuses it, and JASS then shows its feedback.
 */
public final class WingsStartGuard implements Runnable {

    /**
     * Stamina may have come back on the server just before the start arrived there. Then the server has
     * the player in flight and this client does not, so the client says "not flying" once more, a few
     * ticks after a start it took back. That leaves the server a tick of its own to refuse the start.
     * The wait must stay well below the server's {@code FlightState.TAKEN_BACK_WITHIN_TICKS}.
     */
    static final class Confirmation {

        static final int AFTER_TICKS = 3;

        private int in;

        void startTakenBack() {
            in = AFTER_TICKS;
        }

        void flying() {
            in = 0;
        }

        /** One tick without flight; true when the server must be told now. */
        boolean notFlyingTick() {
            return in > 0 && --in == 0;
        }
    }

    private final Confirmation confirmation = new Confirmation();
    private boolean failed;

    @Override
    public void run() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (failed || event.phase != TickEvent.Phase.START || !event.player.world.isRemote) {
            return;
        }
        EntityPlayerSP player = Minecraft.getMinecraft().player;
        if (event.player != player) {
            return;
        }
        try {
            tick(player);
        } catch (RuntimeException | LinkageError e) {
            failed = true;
            DebugLog.warn("Wings: client flight check switched off after an error: " + e);
        }
    }

    private void tick(EntityPlayerSP player) {
        Flight flight = Flights.get(player);
        if (flight == null) {
            return;
        }
        if (flight.isFlying()) {
            ClientStaminaSnapshot snapshot = ClientStaminaApi.getSnapshot();
            if (refuse(ServerFlightCost.isCharged(player.connection), snapshot.isReceived(), snapshot.canSpend())) {
                flight.setIsFlying(false, Flight.PlayerSet.empty());
                confirmation.startTakenBack();
            } else {
                confirmation.flying();
            }
        } else if (confirmation.notFlyingTick()) {
            flight.sync(Flight.PlayerSet.ofOthers());
        }
    }

    static boolean refuse(boolean serverCharges, boolean snapshotReceived, boolean canSpend) {
        return serverCharges && snapshotReceived && !canSpend;
    }
}
