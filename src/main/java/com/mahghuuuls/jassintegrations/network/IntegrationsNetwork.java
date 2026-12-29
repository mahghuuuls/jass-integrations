package com.mahghuuuls.jassintegrations.network;

import com.mahghuuuls.jassintegrations.Tags;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/** This mod's only network channel. It tells clients what the server uses; clients never send on it. */
public final class IntegrationsNetwork {

    private static SimpleNetworkWrapper channel;

    private IntegrationsNetwork() {
    }

    /** Called once during pre-initialization, on both sides and whatever integrations run. */
    public static void register() {
        channel = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
        channel.registerMessage(FlightCostMessage.Handler.class, FlightCostMessage.class, 0, Side.CLIENT);
    }

    public static void sendFlightCost(EntityPlayerMP player, double cost) {
        channel.sendTo(new FlightCostMessage(cost), player);
    }
}
