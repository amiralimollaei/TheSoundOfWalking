package io.github.amiralimollaei.mods.thesoundofwalking;

//? if fabric {
import net.fabricmc.api.ClientModInitializer;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TheSoundOfWalking.initializeClient();
    }
}
//?}
