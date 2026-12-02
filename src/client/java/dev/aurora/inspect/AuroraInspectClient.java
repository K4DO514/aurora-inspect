package dev.aurora.inspect;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AuroraInspectClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        InspectKey.register();
        KillTracker.register();
        ClientTickEvents.END_CLIENT_TICK.register(InspectState::tick);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            AuroraTrail.tick(client);
            KillTracker.tick(client);
            AfterKillEffect.tick(client);
        });
    }
}
