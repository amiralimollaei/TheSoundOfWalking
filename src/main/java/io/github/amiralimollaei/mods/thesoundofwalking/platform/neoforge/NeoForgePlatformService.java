package io.github.amiralimollaei.mods.thesoundofwalking.platform.neoforge;

//? if neoforge {
/*import java.nio.file.Path;
import java.util.function.Consumer;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingDebugHud;
import io.github.amiralimollaei.mods.thesoundofwalking.platform.PlatformService;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
//? if >1.21.1 {
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterDebugEntriesEvent;
//?} else {
/^import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
^///?}
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.common.NeoForge;

public final class NeoForgePlatformService implements PlatformService {
    @Override
    public Path getConfigDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public String unmapClassName(String runtimeName) {
        // NeoForge already uses Mojang class names at runtime.
        return runtimeName;
    }

    //? if >1.21.1 {
    @Override
    public KeyMapping.Category createKeyMappingCategory(Identifier id) {
        return new KeyMapping.Category(id);
    }
    //?}

    @Override
    public void registerClientHooks(Consumer<Minecraft> onTick, SoundEngine engine, WalkingDebugHud debugHud,
            KeyMapping optionsKey, KeyMapping toggleKey) {
        IEventBus modBus = ModList.get().getModContainerById(TheSoundOfWalking.MOD_ID).orElseThrow().getEventBus();
        modBus.addListener((RegisterKeyMappingsEvent event) -> {
            //? if >1.21.1 {
            event.registerCategory(optionsKey.getCategory());
            //?}
            event.register(optionsKey);
            event.register(toggleKey);
        });
        //? if >1.21.1 {
        modBus.addListener((AddClientReloadListenersEvent event) -> event.addListener(SoundEngine.ID, engine));
        modBus.addListener((RegisterDebugEntriesEvent event) -> event.register(WalkingDebugHud.ID, debugHud));
        //?} else {
        /^modBus.addListener((RegisterClientReloadListenersEvent event) -> event.registerReloadListener(engine));
        ^///?}
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> onTick.accept(Minecraft.getInstance()));
    }
}
*///?}
