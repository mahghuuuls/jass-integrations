package com.mahghuuuls.jassintegrations.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.INetHandler;
import net.minecraft.util.text.ITextComponent;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FlightCostMessageTest {

    private static final class Connection implements INetHandler {
        @Override
        public void onDisconnect(ITextComponent reason) {
        }
    }

    private final INetHandler server = new Connection();

    private void receive(double cost) throws ReflectiveOperationException {
        ByteBuf buf = Unpooled.buffer();
        new FlightCostMessage(cost).toBytes(buf);
        FlightCostMessage read = new FlightCostMessage();
        read.fromBytes(buf);
        assertEquals(cost, read.cost());
        assertEquals(0, buf.readableBytes());
        Constructor<MessageContext> context = MessageContext.class.getDeclaredConstructor(INetHandler.class, Side.class);
        context.setAccessible(true);
        new FlightCostMessage.Handler().onMessage(read, context.newInstance(server, Side.CLIENT));
    }

    @Test
    void theClientKnowsTheServersCost() throws ReflectiveOperationException {
        assertFalse(ServerFlightCost.isCharged(server));
        receive(5.0);
        assertTrue(ServerFlightCost.isCharged(server));
        receive(0.0);
        assertFalse(ServerFlightCost.isCharged(server));
    }

    @Test
    void theCostOfOneServerDoesNotCountOnTheNext() throws ReflectiveOperationException {
        receive(5.0);
        assertFalse(ServerFlightCost.isCharged(new Connection()));
        assertFalse(ServerFlightCost.isCharged(null));
    }
}
