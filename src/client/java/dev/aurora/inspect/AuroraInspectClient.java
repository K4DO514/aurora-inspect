package dev.aurora.inspect;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class AuroraInspectClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        InspectKey.register();
        ClientTickEvents.END_CLIENT_TICK.register(InspectState::tick);
    }
}
