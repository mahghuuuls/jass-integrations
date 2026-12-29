package com.mahghuuuls.jassintegrations.client;

import com.mahghuuuls.jassintegrations.CommonProxy;
import com.mahghuuuls.jassintegrations.diagnostic.DebugLog;
import com.mahghuuuls.jassintegrations.integration.IntegrationGate;
import com.mahghuuuls.jassintegrations.integration.wings.WingsIntegration;
import net.minecraftforge.fml.common.Loader;

/** Client start-up: the client parts of every running integration. */
public class ClientProxy extends CommonProxy {

    @Override
    public void startClientParts() {
        IntegrationGate.startClientParts();
        startWingsStartGuard();
    }

    /**
     * Follows the server's flight cost, so it does not depend on this client's own Wings switch. It
     * does nothing until a server says that flying costs stamina.
     */
    private static void startWingsStartGuard() {
        if (!Loader.isModLoaded("wings") || !new WingsIntegration().compatibilityProblems().isEmpty()) {
            return;
        }
        try {
            ((Runnable) Class.forName("com.mahghuuuls.jassintegrations.client.WingsStartGuard").newInstance()).run();
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            DebugLog.warn("Wings: client flight check not started: " + e);
        }
    }
}
