package io.github.amiralimollaei.mods.thesoundofwalking.sound;

import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.google.gson.JsonObject;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingConfig;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack.ConfigLayer;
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
        var presets = selectPresets(pack, playable);
        presets.forEach(target.acoustics()::addAcoustic);
        var names = presets.keySet();

        boolean loaded = !presets.isEmpty();
        loaded |= target.globalBlocks().load(decodeMaps(pack.config(BLOCK_MAP), StateLookup::new, names));
        loadEntityMaps(target, pack, names);
        loaded |= !target.blocks().isEmpty();
        loaded |= forEachLayer(pack, BIOME_MAP, target.biomes().createLoader());
        loaded |= target.golems().load(decodeMaps(pack.config(GOLEM_MAP), GolemLookup::new, names));
        loaded |= target.primitives().load(decodeMaps(pack.config(PRIMITIVE_MAP), PrimitiveLookup::new, names));
        loaded |= forEachLayer(pack, LOCOMOTION_MAP, target.locomotions().createLoader());
        loaded |= forEachLayer(pack, VARIATOR, target.variator()::load);
        return loaded;
    }

    private static HashMap<String, Acoustic> selectPresets(SoundPack pack, Predicate<String> playable) {
        var selected = new HashMap<String, Acoustic>();
        var soundAvailability = new HashMap<String, Boolean>();
        var events = State.values();
        var sounds = new HashSet<String>();
        pack.presets().forEachOrdered(preset -> {
            String name = preset.name();
            var acoustic = preset.acoustic();
            if (preset.allowMissingSoundsOnFirstDefinition() && !selected.containsKey(name)) {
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

    private static void loadEntityMaps(Isolator target, SoundPack pack, Set<String> names) {
        pack.forEachEntityMap((id, layers) -> BuiltInRegistries.ENTITY_TYPE.getOptional(id).ifPresent(type -> {
            var lookup = new Lookup<BlockState>();
            if (lookup.load(decodeMaps(layers, StateLookup::new, names), target.globalBlocks())) {
                target.blocks().put(type, lookup);
            }
        }));
    }

    private static boolean forEachLayer(SoundPack pack, Identifier id, Consumer<Reader> read) {
        return pack.config(id).mapToInt(layer -> layer.read(read) ? 1 : 0).sum() > 0;
    }

    private static <T> Stream<T> decodeMaps(Stream<? extends ConfigLayer> layers, Function<JsonObject, T> read, Set<String> names) {
        return layers.map(layer -> layer.object(json -> {
            json.entrySet().removeIf(entry -> {
                var value = entry.getValue();
                if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString()) {
                    return true;
                }
                for (String name : SoundsKey.of(value.getAsString()).names()) {
                    if (!names.contains(name)) {
                        return true;
                    }
                }
                return false;
            });
            return read.apply(json);
        })).filter(Objects::nonNull);
    }
}
