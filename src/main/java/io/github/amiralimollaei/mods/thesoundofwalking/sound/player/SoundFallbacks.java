package io.github.amiralimollaei.mods.thesoundofwalking.sound.player;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack.SoundEvents;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;

final class SoundFallbacks {
    private static final Identifier FILE = TheSoundOfWalking.id("config/soundfallbacks.json");
    private static final String MONO_NAMESPACE = SoundEvents.namespace(false);
    private static final Codec<Map<Identifier, List<Identifier>>> CODEC = Codec.unboundedMap(
            Identifier.CODEC, Identifier.CODEC.listOf()
    );

    private final Map<Identifier, Entry> entries = new HashMap<>();
    private final Map<String, Identifier> localIds = new HashMap<>();
    private final Map<String, Identifier> positionalIds = new HashMap<>();
    private SoundEvents soundEvents = SoundEvents.NATIVE;

    void load(SoundPack pack) {
        entries.clear();
        localIds.clear();
        positionalIds.clear();
        soundEvents = pack.soundEvents();
        pack.config(FILE).forEachOrdered(layer -> {
            var rules = layer.decode(CODEC);
            if (rules != null) {
                rules.forEach((id, candidates) -> entries.put(id, new Entry(candidates)));
            }
        });
    }

    Identifier soundId(String name, boolean local) {
        if (name.indexOf(':') >= 0) {
            return Identifier.tryParse(name);
        }
        Map<String, Identifier> ids = local ? localIds : positionalIds;
        Identifier cached = ids.get(name);
        if (cached != null) {
            return cached;
        }
        Identifier current = Identifier.tryBuild(SoundEvents.namespace(local), name);
        if (current == null) {
            return null;
        }
        current = soundEvents.preferred(current, local);
        ids.put(name, current);
        return current;
    }

    boolean canPlay(String name, SoundManager manager) {
        Identifier local = soundId(name, true);
        return local != null && (SoundEvents.isPlayable(local, manager) || findFallback(local, manager) != null)
                && (name.indexOf(':') >= 0 || canPlayPositionally(name, manager));
    }

    private boolean canPlayPositionally(String name, SoundManager manager) {
        Identifier positional = soundId(name, false);
        return SoundEvents.isPlayable(positional, manager) || findFallback(positional, manager) != null;
    }

    Identifier resolve(Identifier requested, SoundManager manager) {
        Entry entry = entries.get(requested);
        if (entry == null && isMono(requested)) {
            entry = new Entry(List.of());
            entries.put(requested, entry);
        }
        if (entry == null) {
            Identifier alias = soundEvents.fallbackAlias(requested);
            if (alias != null && !SoundEvents.isPlayable(requested, manager)) {
                Identifier fallback = findFallback(requested, null, alias, manager);
                if (fallback != null) {
                    return fallback;
                }
            }
            return requested;
        }
        if (entry.resolved == null) {
            if (SoundEvents.isPlayable(requested, manager)) {
                entry.resolved = requested;
            } else {
                Identifier selected = findFallback(requested, manager);
                if (selected == null) {
                    TheSoundOfWalking.logger.warn("No playable sound fallback for {}", requested);
                    entry.resolved = requested; // leave missing-sound handling to Minecraft
                } else {
                    TheSoundOfWalking.logger.info("Sound fallback: {} -> {}", requested, selected);
                    entry.resolved = selected;
                }
            }
        }
        return entry.resolved;
    }

    Identifier findFallback(Identifier requested, SoundManager manager) {
        return findFallback(requested, entries.get(requested), soundEvents.fallbackAlias(requested), manager);
    }

    private Identifier findFallback(Identifier requested, Entry entry, Identifier alias, SoundManager manager) {
        if (entry == null && alias == null && !isMono(requested)) {
            return null;
        }
        var visited = new HashSet<Identifier>();
        var pending = new ArrayDeque<Identifier>();
        visited.add(requested);
        pushCandidates(pending, requested, entry, alias);
        while (!pending.isEmpty()) {
            Identifier candidate = pending.pop();
            if (!visited.add(candidate)) {
                continue;
            }
            if (SoundEvents.isPlayable(candidate, manager)) {
                return candidate;
            }
            pushCandidates(pending, candidate, entries.get(candidate), soundEvents.fallbackAlias(candidate));
        }
        return null;
    }

    private static boolean isMono(Identifier id) {
        return id.getNamespace().equals(MONO_NAMESPACE);
    }

    private static void pushCandidates(ArrayDeque<Identifier> pending, Identifier requested, Entry entry, Identifier alias) {
        // try a stereo event too
        if (isMono(requested)) {
            pending.push(TheSoundOfWalking.id(requested.getPath()));
        }
        if (alias != null) {
            pending.push(alias);
        }
        if (entry != null) {
            List<Identifier> candidates = entry.candidates;
            for (int i = candidates.size() - 1; i >= 0; i--) {
                pending.push(candidates.get(i));
            }
        }
    }

    private static final class Entry {
        final List<Identifier> candidates;
        Identifier resolved;

        Entry(List<Identifier> candidates) {
            this.candidates = candidates;
        }
    }
}
