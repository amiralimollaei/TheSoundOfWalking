package io.github.amiralimollaei.mods.thesoundofwalking.platform;

import java.nio.file.Path;
import java.util.function.Consumer;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingDebugHud;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public interface PlatformService {
    //? if fabric {
    PlatformService INSTANCE = new io.github.amiralimollaei.mods.thesoundofwalking.platform.fabric.FabricPlatformService();
    //?} else {
    /*PlatformService INSTANCE = new io.github.amiralimollaei.mods.thesoundofwalking.platform.neoforge.NeoForgePlatformService();
    *///?}

    Path getConfigDir();

    String unmapClassName(String runtimeName);

    //? if >1.21.1 {
    KeyMapping.Category createKeyMappingCategory(Identifier id);
    //?}

    void registerClientHooks(Consumer<Minecraft> onTick, SoundEngine engine, WalkingDebugHud debugHud,
            KeyMapping optionsKey, KeyMapping toggleKey);
}
