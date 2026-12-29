package com.mahghuuuls.jassintegrations.network;

import net.minecraft.network.INetHandler;

import java.lang.ref.WeakReference;

/**
 * Client side: the Wings flight cost that a server told this client. It counts only for the connection
 * it came on, so nothing has to be reset when the player leaves: Forge does not always report the end
 * of a singleplayer world, and a server where flight is free may never send a cost.
 */
public final class ServerFlightCost {

    /** The last cost told, or {@code null}. Written on the network thread, read on the client thread. */
    private static volatile ServerFlightCost last;

    private final WeakReference<INetHandler> connection;
    private final double cost;

    private ServerFlightCost(INetHandler connection, double cost) {
        this.connection = new WeakReference<>(connection);
        this.cost = cost;
    }

    /** Whether the server at the other end of this connection charges for flying with Wings. */
    public static boolean isCharged(INetHandler connection) {
        ServerFlightCost told = last;
        return told != null && told.cost > 0.0 && connection != null && told.connection.get() == connection;
    }

    static void set(INetHandler connection, double cost) {
        last = new ServerFlightCost(connection, cost);
    }
}
