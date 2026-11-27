package io.github.amiralimollaei.mods.thesoundofwalking.sound.pack;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import io.github.amiralimollaei.mods.thesoundofwalking.util.ResourceUtils;
import io.github.amiralimollaei.mods.thesoundofwalking.util.ResourceUtils.Layer;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

record MinecraftSoundPack(ResourceManager resources) implements SoundPack {
    private static final FileToIdConverter PRESETS = FileToIdConverter.json("config/acoustics");
    private static final FileToIdConverter ENTITY_MAPS = FileToIdConverter.json("config/blockmaps/entity");

    @Override
    public Stream<Layer> config(Identifier id) {
        return ResourceUtils.layers(resources, id);
    }

    @Override
    public Stream<Preset> presets() {
        return splitPresets(TheSoundOfWalking.MOD_ID::equals)
                .map(layer -> decodePreset(layer, true)).filter(Objects::nonNull);
    }

    @Override
    public void forEachEntityMap(BiConsumer<Identifier, Stream<? extends ConfigLayer>> consumer) {
        ENTITY_MAPS.listMatchingResourceStacks(resources).forEach((file, stack) ->
                consumer.accept(ENTITY_MAPS.fileToId(file), stack.stream().map(resource -> new Layer(file, resource))));
    }

    Stream<Layer> splitPresets(Predicate<String> namespace) {
        return PRESETS.listMatchingResourceStacks(resources).entrySet().stream()
                .filter(entry -> namespace.test(entry.getKey().getNamespace()))
                .flatMap(entry -> entry.getValue().stream().map(resource -> new Layer(entry.getKey(), resource)));
    }

    @Nullable
    static Preset decodePreset(Layer layer, boolean allowMissingSounds) {
        Acoustic acoustic = layer.decode(Acoustic.CODEC);
        return acoustic == null ? null : new Preset(PRESETS.fileToId(layer.id()).getPath(), acoustic, allowMissingSounds);
    }
}
