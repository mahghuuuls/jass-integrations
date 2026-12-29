package com.mahghuuuls.jassintegrations.integration.wings;

import com.mahghuuuls.jass.api.IStaminaService;
import com.mahghuuuls.jass.api.JassActions;
import com.mahghuuuls.jass.api.JassApi;
import com.mahghuuuls.jass.api.StaminaCostEvent;
import com.mahghuuuls.jassintegrations.Tags;
import com.mahghuuuls.jassintegrations.config.Settings;
import com.mahghuuuls.jassintegrations.diagnostic.DebugLog;
import com.mahghuuuls.jassintegrations.network.IntegrationsNetwork;
import me.paulf.wings.server.apparatus.FlightApparatuses;
import me.paulf.wings.server.flight.Flight;
import me.paulf.wings.server.flight.Flights;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Server side of Wings flight: each tick in flight costs stamina, the flight stops when JASS does not
 * let it go on, and the fall that follows does no fall damage. JASS alone decides who pays and how
 * much. Runs at the start of the player tick; Wings works at its end. On any error it switches itself
 * off with one warning.
 */
public final class WingsFlightHandler {

    static final ResourceLocation ACTION = new ResourceLocation(Tags.MOD_ID, "wings_flight");

    /** Players in flight or in a safe fall. Server thread only. */
    private final Map<EntityPlayer, FlightState> states = new WeakHashMap<>();
    /** The flight cost each player's client was last told. Server thread only. */
    private final Map<EntityPlayer, Double> sentCosts = new WeakHashMap<>();
    private boolean failed;

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.START || player.world.isRemote) {
            return;
        }
        double cost = failed ? 0.0 : Settings.current().wingsFlightCost;
        try {
            tellClient(player, cost);
            if (!failed) {
                tick(player, cost);
            }
        } catch (RuntimeException | LinkageError e) {
            fail(e);
        }
    }

    private void tick(EntityPlayer player, double cost) {
        Flight flight = Flights.get(player);
        if (flight == null) {
            return;
        }
        if (flight.isFlying() && cost > 0.0) {
            pay(player, flight, cost);
        }
        FlightState state = states.get(player);
        if (state == null) {
            return;
        }
        if (!flight.isFlying()) {
            state.notFlyingTick();
        }
        if (state.isSafeFall()) {
            String end = safeFallEnd(player);
            if (end == null) {
                player.fallDistance = 0.0F;
            } else {
                endSafeFall(player, state, end);
            }
        }
        if (state.isIdle()) {
            states.remove(player);
        }
    }

    private void pay(EntityPlayer player, Flight flight, double cost) {
        IStaminaService service = JassApi.getStaminaService();
        if (service.getState(player) == null) {
            // No JASS session: JASS treats the player as exempt.
            return;
        }
        boolean allowed = service.drainContinuousTick(player, ACTION, cost, true).isSuccessful();
        FlightState state = states.computeIfAbsent(player, p -> new FlightState());
        boolean wasSafe = state.isSafeFall();
        FlightState.Outcome outcome = state.flyingTick(allowed, !player.onGround);
        if (outcome == FlightState.Outcome.FLYING) {
            if (wasSafe && !state.isSafeFall()) {
                logSafeFallEnd(player, "flies again");
            }
            return;
        }
        flight.setIsFlying(false, Flight.PlayerSet.ofAll());
        DebugLog.debug(() -> "Wings flight by " + player.getName() + (outcome == FlightState.Outcome.STOPPED
                ? ": stopped (no stamina)" + (state.isSafeFall() ? ", safe fall starts" : "")
                : ": start refused (no stamina)"));
    }

    /** Why the safe fall ends now, or {@code null} while it lasts. */
    private static String safeFallEnd(EntityPlayer player) {
        if (!player.isEntityAlive()) {
            return "died";
        }
        if (player.onGround) {
            return "landed";
        }
        if (player.isInWater()) {
            return "in water";
        }
        return FlightApparatuses.find(player).isEmpty() ? "wings taken off" : null;
    }

    /**
     * The landing of a safe fall. The fall distance is reset each tick too, but several movement
     * packets can arrive between two ticks.
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public void onFall(LivingFallEvent event) {
        if (failed || event.getEntityLiving().world.isRemote || !(event.getEntityLiving() instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.getEntityLiving();
        FlightState state = states.get(player);
        if (state != null && state.isSafeFall()) {
            event.setCanceled(true);
            endSafeFall(player, state, "landed");
        }
    }

    /** Sprinting is free while the flight is paid. */
    @SubscribeEvent
    public void onStaminaCost(StaminaCostEvent event) {
        if (failed || !JassActions.SPRINT.equals(event.getAction()) || Settings.current().wingsFlightCost <= 0.0) {
            return;
        }
        try {
            Flight flight = Flights.get(event.getPlayer());
            if (flight != null && flight.isFlying()) {
                event.setCanceled(true);
            }
        } catch (RuntimeException | LinkageError e) {
            fail(e);
        }
    }

    /** Tells a client the flight cost in use when it was not told this value yet: after a join or a changed setting. */
    private void tellClient(EntityPlayer player, double cost) {
        if (!(player instanceof EntityPlayerMP) || ((EntityPlayerMP) player).connection == null) {
            return;
        }
        Double sent = sentCosts.get(player);
        if (sent == null || sent != cost) {
            sentCosts.put(player, cost);
            IntegrationsNetwork.sendFlightCost((EntityPlayerMP) player, cost);
        }
    }

    private static void endSafeFall(EntityPlayer player, FlightState state, String reason) {
        state.endSafeFall();
        logSafeFallEnd(player, reason);
    }

    private static void logSafeFallEnd(EntityPlayer player, String reason) {
        DebugLog.debug(() -> "Wings flight by " + player.getName() + ": safe fall ended (" + reason + ")");
    }

    private void fail(Throwable e) {
        if (failed) {
            // Only telling the clients failed again; the warning is out.
            return;
        }
        failed = true;
        states.clear();
        DebugLog.warn("Wings: flight cost switched off after an error: " + e);
    }
}
