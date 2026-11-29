package io.github.amiralimollaei.mods.thesoundofwalking.sound;

import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.mojang.serialization.Codec;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingConfig;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.SoundPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.world.GolemLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Lookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.PrimitiveLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;
import io.github.amiralimollaei.mods.thesoundofwalking.world.StateLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

final class SoundPackLoader {
    private static final Identifier BLOCK_MAP = TheSoundOfWalking.id("config/blockmap.json");
    private static final Identifier BLOCK_MAP_FALLBACKS = TheSoundOfWalking.id("config/blockmapfallbacks.json");
    private static final Codec<Map<String, String>> BLOCK_MAP_FALLBACK_CODEC = Codec.unboundedMap(Codec.STRING, Codec.STRING);
    private static final Identifier BIOME_MAP = TheSoundOfWalking.id("config/biomevariancemap.json");
    private static final Identifier GOLEM_MAP = TheSoundOfWalking.id("config/golemmap.json");
    private static final Identifier LOCOMOTION_MAP = TheSoundOfWalking.id("config/locomotionmap.json");
    private static final Identifier PRIMITIVE_MAP = TheSoundOfWalking.id("config/primitivemap.json");
    private static final Identifier VARIATOR = TheSoundOfWalking.id("config/variator.json");

    private final WalkingConfig config;
    private final SoundPlayer soundPlayer;
    private Isolator active;
    private boolean hasData;

    SoundPackLoader(WalkingConfig config, SoundPlayer soundPlayer) {
        this.config = config;
        this.soundPlayer = soundPlayer;
        clear();
    }

    Isolator active() {
        return active;
    }

    boolean hasData() {
        return hasData;
    }

    void reload(SoundPack pack, Predicate<String> playable) {
        var next = new Isolator(config, soundPlayer);
        hasData = loadInto(next, pack, playable);
        active = next;
    }

    void clear() {
        active = new Isolator(config, soundPlayer);
        hasData = false;
    }

    private static boolean loadInto(Isolator target, SoundPack pack, Predicate<String> playable) {
        var blockFallbacks = new HashMap<String, String>();
        pack.config(BLOCK_MAP_FALLBACKS).map(layer -> layer.decode(BLOCK_MAP_FALLBACK_CODEC))
                .filter(Objects::nonNull).forEachOrdered(blockFallbacks::putAll);
        var presets = selectPresets(pack, playable, blockFallbacks.keySet());
        presets.forEach(target.acoustics()::addAcoustic);
        var names = presets.keySet();
        var unknownBlocks = new LinkedHashSet<Identifier>();
        var blockDecoder = mapDecoder(json -> new StateLookup(json, unknownBlocks::add), names, blockFallbacks);

        boolean loaded = !presets.isEmpty();
        loaded |= target.globalBlocks().load(pack.configObjects(BLOCK_MAP, blockDecoder));
        loadEntityMaps(target, pack, blockDecoder);
        loaded |= !target.blocks().isEmpty();
        loaded |= forEachLayer(pack, BIOME_MAP, target.biomes().createLoader());
        loaded |= target.golems().load(pack.configObjects(GOLEM_MAP, mapDecoder(GolemLookup::new, names, Map.of())));
        loaded |= target.primitives().load(pack.configObjects(PRIMITIVE_MAP, mapDecoder(PrimitiveLookup::new, names, Map.of())));
        loaded |= forEachLayer(pack, LOCOMOTION_MAP, target.locomotions().createLoader());
        loaded |= forEachLayer(pack, VARIATOR, target.variator()::load);
        var unknownEntities = new LinkedHashSet<Identifier>();
        target.locomotions().forEachUnknownType(unknownEntities::add);
        if (!unknownBlocks.isEmpty() || !unknownEntities.isEmpty()) {
            TheSoundOfWalking.logger.warn(
                    "Sound pack mappings reference {} unavailable block IDs and {} unavailable entity IDs. This is normal for packs that support other game versions or mods.",
                    unknownBlocks.size(), unknownEntities.size());
            TheSoundOfWalking.logger.debug("Unavailable mapping IDs: blocks={}, entities={}", unknownBlocks, unknownEntities);
        }
        return loaded;
    }

    private static HashMap<String, Acoustic> selectPresets(SoundPack pack, Predicate<String> playable,
            Set<String> acousticNamesWithFallbacks) {
        var selected = new HashMap<String, Acoustic>();
        var soundAvailability = new HashMap<String, Boolean>();
        var events = State.values();
        var sounds = new HashSet<String>();
        pack.presets().forEachOrdered(preset -> {
            String name = preset.name();
            var acoustic = preset.acoustic();
            if (preset.allowMissingSoundsOnFirstDefinition() && !selected.containsKey(name)
                    && !acousticNamesWithFallbacks.contains(name)) {
                selected.put(name, acoustic);
                return;
            }
            sounds.clear();
            for (State event : events) {
                acoustic.forEachSound(event, sounds::add);
            }
            if (sounds.stream().allMatch(sound -> soundAvailability.computeIfAbsent(sound, playable::test))) {
                selected.put(name, acoustic);
            }
        });
        return selected;
    }

    private static void loadEntityMaps(Isolator target, SoundPack pack, Function<JsonObject, StateLookup> decoder) {
        pack.forEachEntityMap((id, layers) -> BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(type -> {
            var lookup = new Lookup<BlockState>();
            var maps = layers.map(layer -> layer.object(decoder)).filter(Objects::nonNull);
            if (lookup.load(maps, target.globalBlocks())) {
                target.blocks().put(type, lookup);
            }
        }));
    }

    private static boolean forEachLayer(SoundPack pack, Identifier id, Consumer<Reader> read) {
        return pack.config(id).mapToInt(layer -> layer.read(read) ? 1 : 0).sum() > 0;
    }

    private static <T> Function<JsonObject, T> mapDecoder(Function<JsonObject, T> read, Set<String> names,
            Map<String, String> fallbacks) {
        return json -> {
            json.entrySet().removeIf(entry -> {
                var value = entry.getValue();
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                    return true;
                }
                var sound = SoundsKey.of(value.getAsString());
                if (!hasAcoustics(sound, names)) {
                    String replacement = replaceMissingAcoustics(sound, names, fallbacks);
                    if (replacement == null) {
                        return true;
                    }
                    entry.setValue(new JsonPrimitive(replacement));
                }
                return false;
            });
            return read.apply(json);
        };
    }

    private static boolean hasAcoustics(SoundsKey sound, Set<String> names) {
        for (String name : sound.names()) {
            if (!names.contains(name)) {
                return false;
            }
        }
        return true;
    }

    private static String replaceMissingAcoustics(SoundsKey sound, Set<String> names, Map<String, String> fallbacks) {
        if (fallbacks.isEmpty()) {
            return null;
        }
        var result = new StringJoiner(",");
        for (String name : sound.names()) {
            if (names.contains(name)) {
                result.add(name);
                continue;
            }
            String fallback = fallbacks.get(name);
            if (fallback == null) {
                return null;
            }
            var replacement = SoundsKey.of(fallback);
            if (replacement.names().length == 0 || !hasAcoustics(replacement, names)) {
                return null;
            }
            result.add(replacement.raw());
        }
        return result.toString();
    }
}
