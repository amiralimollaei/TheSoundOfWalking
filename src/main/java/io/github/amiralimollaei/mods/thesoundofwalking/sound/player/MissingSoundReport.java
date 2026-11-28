package io.github.amiralimollaei.mods.thesoundofwalking.sound.player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.Isolator;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack.SoundEvents;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSounds;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Lookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.PrimitiveLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Substrates;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundManager;
//? if >1.21.1 {
import net.minecraft.core.component.DataComponents;
//?} else {
/*import net.minecraft.world.item.Equipable;*/
//?}
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.block.SoundType;

final class MissingSoundReport {
    private static final Identifier INTENTIONALLY_EMPTY = Identifier.parse("minecraft:intentionally_empty");
    private static final List<String> STEP_SUBSTRATES = List.of(
            Substrates.DEFAULT,
            Substrates.CARPET,
            Substrates.FENCE,
            Substrates.FOLIAGE,
            Substrates.WET
    );
    private static final List<SoundsKey> STEP_ASSOCIATIONS = List.of(
            SoundsKey.SWIM_WATER,
            SoundsKey.SWIM_LAVA,
            SoundsKey.WATERFINE,
            SoundsKey.LAVAFINE,
            SoundsKey.SWIFT,
            SoundsKey.WING
    );

    private final SoundFallbacks fallbacks;
    private final SoundManager sounds;
    private final Map<Identifier, Issue> checked = new HashMap<>();
    private final Map<String, Issue> issues = new TreeMap<>();

    MissingSoundReport(SoundFallbacks fallbacks, SoundManager sounds) {
        this.fallbacks = fallbacks;
        this.sounds = sounds;
    }

    JsonObject collect(Isolator isolator) {
        Set<String> reachable = new HashSet<>();
        for (SoundsKey association : STEP_ASSOCIATIONS) {
            addAcoustics(reachable, association);
        }
        collectBlockSounds(isolator, reachable);
        for (var type : BuiltInRegistries.ENTITY_TYPE) {
            addMappedAcoustics(reachable, isolator.golems(), type);
        }
        collectFootwearSounds(isolator, reachable);

        isolator.acoustics().forEachSound(reachable, (acoustic, name) -> {
            String source = "acoustic:" + acoustic;
            if (name.indexOf(':') >= 0) {
                checkName(name, source);
            } else {
                checkUnqualified(name, true, source);
                checkUnqualified(name, false, source);
            }
        });

        var needsFallback = new JsonObject();
        var coveredByFallback = new JsonObject();
        var invalidIds = new JsonObject();
        issues.forEach((name, issue) -> {
            var entry = new JsonObject();
            entry.addProperty("reason", issue.reason());
            var sources = new JsonArray();
            issue.sources().forEach(sources::add);
            entry.add("sources", sources);
            if (issue.fallback() != null) {
                entry.addProperty("fallback", issue.fallback().toString());
                coveredByFallback.add(name, entry);
            } else if (issue.reason().equals("invalid_id")) {
                invalidIds.add(name, entry);
            } else {
                needsFallback.add(name, entry);
            }
        });
        var report = new JsonObject();
        report.add("needs_fallback", needsFallback);
        report.add("covered_by_fallback", coveredByFallback);
        report.add("invalid_ids", invalidIds);
        return report;
    }

    @SuppressWarnings("deprecation")
    private void collectBlockSounds(Isolator isolator, Set<String> reachable) {
        var level = Minecraft.getInstance().level;
        var soundTypes = new HashSet<SoundType>();
        for (var block : BuiltInRegistries.BLOCK) {
            String source = "block:" + BuiltInRegistries.BLOCK.getKey(block);
            for (var state : block.getStateDefinition().getPossibleStates()) {
                if (state.isAir() || state.liquid()) {
                    continue;
                }
                addMappedAcoustics(reachable, isolator.globalBlocks(), state);
                for (var lookup : isolator.blocks().values()) {
                    addMappedAcoustics(reachable, lookup, state);
                }
                var group = BlockSounds.get(state, level);
                var event = BlockSounds.stepSound(group);
                if (event != null) {
                    //~ if >1.21.1 getLocation -> location
                    checkEvent(event.location(), source);
                    if (soundTypes.add(group)) {
                        addAcoustics(reachable, isolator.primitives().getAssociation(event, PrimitiveLookup.getSubstrate(group)));
                    }
                }
            }
        }
    }

    private static void collectFootwearSounds(Isolator isolator, Set<String> reachable) {
        for (var item : BuiltInRegistries.ITEM) {
            //? if >1.21.1 {
            var equipment = item.components().get(DataComponents.EQUIPPABLE);
            if (equipment != null && equipment.slot() == EquipmentSlot.FEET) {
            //?} else {
            /*var equipment = Equipable.get(item.getDefaultInstance());
            if (equipment != null && equipment.getEquipmentSlot() == EquipmentSlot.FEET) {*/
            //?}
                //? if >=26.4-* {
                /*var sound = equipment.equipSound().orElse(null);*/
                //?} else {
                //~ if >1.21.1 getEquipSound -> equipSound
                var sound = equipment.equipSound();
                //?}
                if (sound != null) {
                    addAcoustics(reachable, isolator.primitives().getAssociation(sound.value(), Substrates.DEFAULT));
                }
            }
        }
    }

    private static <T> void addMappedAcoustics(Set<String> reachable, Lookup<T> lookup, T key) {
        for (String substrate : STEP_SUBSTRATES) {
            addAcoustics(reachable, lookup.getAssociation(key, substrate));
        }
    }

    private static void addAcoustics(Set<String> reachable, SoundsKey association) {
        for (String name : association.names()) {
            reachable.add(name);
        }
    }

    private void checkUnqualified(String name, boolean local, String source) {
        Identifier id = fallbacks.soundId(name, local);
        if (id == null) {
            checkName(SoundEvents.namespace(local) + ':' + name, source);
        } else {
            checkEvent(id, source);
        }
    }

    private void checkName(String name, String source) {
        Identifier id = Identifier.tryParse(name);
        if (id == null) {
            issues.computeIfAbsent(name, key -> new Issue("invalid_id", null, new TreeSet<>())).sources().add(source);
        } else {
            checkEvent(id, source);
        }
    }

    private void checkEvent(Identifier id, String source) {
        // vanilla hardcodes this event for "silence", so it does not have playable samples
        if (INTENTIONALLY_EMPTY.equals(id)) {
            return;
        }

        Issue issue = checked.get(id);
        if (issue == null && !checked.containsKey(id)) {
            var event = sounds.getSoundEvent(id);
            if (event == null || event.getWeight() <= 0) {
                issue = new Issue(event == null ? "unknown_event" : "no_playable_samples",
                        fallbacks.findFallback(id, sounds), new TreeSet<>());
                issues.put(id.toString(), issue);
            }
            checked.put(id, issue);
        }
        if (issue != null) {
            issue.sources().add(source);
        }
    }

    private record Issue(String reason, Identifier fallback, Set<String> sources) { }
}
