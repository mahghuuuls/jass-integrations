package com.mahghuuuls.jassintegrations.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/** Server to client: the Wings flight cost per second that the server uses; 0 when flight is free. */
public final class FlightCostMessage implements IMessage {

    private double cost;

    /** For Forge, which then calls {@link #fromBytes}. */
    public FlightCostMessage() {
    }

    FlightCostMessage(double cost) {
        this.cost = cost;
    }

    double cost() {
        return cost;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        cost = buf.readDouble();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeDouble(cost);
    }

    public static final class Handler implements IMessageHandler<FlightCostMessage, IMessage> {

        /** Only stores one value, which is safe from the network thread. */
        @Override
        public IMessage onMessage(FlightCostMessage message, MessageContext context) {
            ServerFlightCost.set(context.netHandler, message.cost());
            return null;
        }
    }
}
