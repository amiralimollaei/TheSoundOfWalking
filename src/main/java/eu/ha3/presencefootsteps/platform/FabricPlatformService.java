package eu.ha3.presencefootsteps.platform;

//? if fabric {
import java.nio.file.Path;
import java.util.function.Consumer;

import eu.ha3.presencefootsteps.PFDebugHud;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.MappingResolver;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

final class FabricPlatformService implements PlatformService {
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

    @Override
    public KeyMapping.Category createKeyMappingCategory(Identifier id) {
        return KeyMapping.Category.register(id);
    }

    @Override
    public void registerClientHooks(Consumer<Minecraft> onTick, SoundEngine engine, PFDebugHud debugHud,
            KeyMapping optionsKey, KeyMapping toggleKey) {
        KeyMappingHelper.registerKeyMapping(optionsKey);
        KeyMappingHelper.registerKeyMapping(toggleKey);
        ClientTickEvents.END_CLIENT_TICK.register(onTick::accept);
        ResourceLoader.get(PackType.CLIENT_RESOURCES).registerReloadListener(SoundEngine.ID, engine);
        DebugScreenEntries.register(PFDebugHud.ID, debugHud);
    }
}
//?}
