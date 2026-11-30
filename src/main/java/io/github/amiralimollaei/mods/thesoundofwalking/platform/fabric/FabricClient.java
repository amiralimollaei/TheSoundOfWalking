package io.github.amiralimollaei.mods.thesoundofwalking.platform.fabric;

//? if fabric {
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import net.fabricmc.api.ClientModInitializer;

public final class FabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TheSoundOfWalking.initializeClient();
    }
}
//?}
