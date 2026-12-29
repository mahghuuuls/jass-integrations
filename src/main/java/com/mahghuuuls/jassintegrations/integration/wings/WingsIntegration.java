package com.mahghuuuls.jassintegrations.integration.wings;

import com.mahghuuuls.jassintegrations.integration.IntegrationGate;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Entry class of the Wings integration; created by {@link IntegrationGate} by name. Makes flying with
 * Wings cost stamina. Its client part does not depend on this client's own switch, so the client
 * proxy starts that one.
 */
public final class WingsIntegration implements IntegrationGate.Integration {

    private static final String FLIGHTS = "me.paulf.wings.server.flight.Flights";
    private static final String FLIGHT = "me.paulf.wings.server.flight.Flight";
    private static final String PLAYER_SET = "me.paulf.wings.server.flight.Flight$PlayerSet";
    private static final String APPARATUSES = "me.paulf.wings.server.apparatus.FlightApparatuses";

    @Override
    public List<String> compatibilityProblems() {
        return compatibilityProblems(FLIGHTS, FLIGHT, PLAYER_SET, APPARATUSES);
    }

    static List<String> compatibilityProblems(String flights, String flight, String playerSet, String apparatuses) {
        List<String> missing = new ArrayList<>();
        if (!IntegrationGate.hasMethod(flights, "get", "net.minecraft.entity.player.EntityPlayer")) {
            missing.add("Flights.get(EntityPlayer)");
        }
        if (!IntegrationGate.hasMethod(flight, "isFlying")) {
            missing.add("Flight.isFlying()");
        }
        if (!IntegrationGate.hasMethod(flight, "setIsFlying", "boolean", playerSet)) {
            missing.add("Flight.setIsFlying(boolean, PlayerSet)");
        }
        if (!IntegrationGate.hasMethod(flight, "sync", playerSet)) {
            missing.add("Flight.sync(PlayerSet)");
        }
        if (!IntegrationGate.hasMethod(apparatuses, "find", "net.minecraft.entity.EntityLivingBase")) {
            missing.add("FlightApparatuses.find(EntityLivingBase)");
        }
        if (missing.isEmpty()) {
            return missing;
        }
        return Collections.singletonList("Wings 1.1.6 or later needed (" + String.join(", ", missing) + " not found)");
    }

    @Override
    public void start() {
        MinecraftForge.EVENT_BUS.register(new WingsFlightHandler());
    }
}
