package eu.ha3.presencefootsteps.sound.player;

import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import eu.ha3.presencefootsteps.util.ResourceUtils;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

final class SoundFallbacks {
    private static final Identifier FILE = PresenceFootsteps.id("config/soundfallbacks.json");
    private static final Codec<Map<Identifier, List<Identifier>>> CODEC = Codec.unboundedMap(
            Identifier.CODEC, Identifier.CODEC.listOf()
    );

    private final Map<Identifier, Entry> entries = new HashMap<>();

    void load(ResourceManager manager) {
        entries.clear();
        ResourceUtils.load(
                FILE, manager,
                json -> CODEC.parse(JsonOps.INSTANCE, json).getOrThrow()
        ).forEachOrdered(layer -> layer.forEach(
                (id, candidates) -> entries.put(id, new Entry(candidates))
        ));
    }

    Identifier resolve(Identifier requested, SoundManager manager) {
        Entry entry = entries.get(requested);
        if (entry == null) {
            return requested;
        }
        if (entry.resolved == null) {
            if (isPlayable(requested, manager)) {
                entry.resolved = requested;
            } else {
                Identifier selected = findFallback(requested, entry, manager);
                if (selected == null) {
                    PresenceFootsteps.logger.warn("No playable sound fallback for {}", requested);
                    entry.resolved = requested; // leave missing-sound handling to Minecraft
                } else {
                    PresenceFootsteps.logger.info("Sound fallback: {} -> {}", requested, selected);
                    entry.resolved = selected;
                }
            }
        }
        return entry.resolved;
    }

    Identifier findFallback(Identifier requested, SoundManager manager) {
        Entry entry = entries.get(requested);
        return entry == null ? null : findFallback(requested, entry, manager);
    }

    private Identifier findFallback(Identifier requested, Entry root, SoundManager manager) {
        var visited = new HashSet<Identifier>();
        var pending = new ArrayDeque<Identifier>();
        visited.add(requested);
        pushCandidates(pending, root);
        while (!pending.isEmpty()) {
            Identifier candidate = pending.pop();
            if (!visited.add(candidate)) {
                continue;
            }
            if (isPlayable(candidate, manager)) {
                return candidate;
            }
            Entry entry = entries.get(candidate);
            if (entry != null) {
                pushCandidates(pending, entry);
            }
        }
        return null;
    }

    private static void pushCandidates(ArrayDeque<Identifier> pending, Entry entry) {
        // Push in reverse so the first candidate and its descendants are checked first.
        List<Identifier> candidates = entry.candidates;
        for (int i = candidates.size() - 1; i >= 0; i--) {
            pending.push(candidates.get(i));
        }
    }

    private static boolean isPlayable(Identifier id, SoundManager manager) {
        var event = manager.getSoundEvent(id);
        return event != null && event.getWeight() > 0;
    }

    private static final class Entry {
        final List<Identifier> candidates;
        Identifier resolved;

        Entry(List<Identifier> candidates) {
            this.candidates = candidates;
        }
    }
}
