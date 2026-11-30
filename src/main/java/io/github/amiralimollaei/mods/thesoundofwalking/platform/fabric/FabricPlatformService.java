package io.github.amiralimollaei.mods.thesoundofwalking.platform.fabric;

//? if fabric {
import java.nio.file.Path;
import java.util.function.Consumer;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingDebugHud;
import io.github.amiralimollaei.mods.thesoundofwalking.platform.PlatformService;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
//~ if >=26.1 'keybinding.v1.KeyBindingHelper' -> 'keymapping.v1.KeyMappingHelper'
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
//? if >1.21.1 {
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
//? if >=26.4-* {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
*///?} else {
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
//?}
//?} else {
/*import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
*///?}
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

public final class FabricPlatformService implements PlatformService {
    @Override
    public Path getConfigDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public String unmapClassName(String runtimeName) {
        try {
            MappingResolver resolver = FabricLoader.getInstance().getMappingResolver();
            String namespace = resolver.getNamespaces().contains("named") ? "named" : "intermediary";
            return resolver.unmapClassName(namespace, runtimeName);
        } catch (Throwable ignore) {
            return runtimeName;
        }
    }

    //? if >1.21.1 {
    @Override
    public KeyMapping.Category createKeyMappingCategory(Identifier id) {
        return KeyMapping.Category.register(id);
    }
    //?}

    @Override
    public void registerClientHooks(Consumer<Minecraft> onTick, SoundEngine engine, WalkingDebugHud debugHud,
            KeyMapping optionsKey, KeyMapping toggleKey) {
        //~ if >=26.1 'KeyBindingHelper.registerKeyBinding' -> 'KeyMappingHelper.registerKeyMapping'
        KeyMappingHelper.registerKeyMapping(optionsKey);
        //~ if >=26.1 'KeyBindingHelper.registerKeyBinding' -> 'KeyMappingHelper.registerKeyMapping'
        KeyMappingHelper.registerKeyMapping(toggleKey);
        //? if >1.21.1 {
        //~ if >=26.1 registerReloader -> registerReloadListener
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(SoundEngine.ID, engine);
        //? if >=26.4-* {
        /*Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, WalkingDebugHud.ID, debugHud);
        *///?} else {
        DebugScreenEntries.register(WalkingDebugHud.ID, debugHud);
        //?}
        //?} else {
        /*ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(engine);
        *///?}
        ClientTickEvents.END_CLIENT_TICK.register(onTick::accept);
    }
}
//?}
