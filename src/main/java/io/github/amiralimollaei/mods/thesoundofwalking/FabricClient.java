package io.github.amiralimollaei.mods.thesoundofwalking;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;

public final class PFFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        PresenceFootsteps.initializeClient();
    }
}
//?}
