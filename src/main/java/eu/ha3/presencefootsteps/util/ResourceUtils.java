package eu.ha3.presencefootsteps.util;

import java.io.InputStreamReader;
import java.io.Reader;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonObject;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.mojang.serialization.Codec;

import eu.ha3.presencefootsteps.PresenceFootsteps;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
//? if >1.21.1 {
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
//?} else {
/*import java.util.HashMap;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonToken;
import com.mojang.serialization.JsonOps;*/
//?}

public interface ResourceUtils {
    static boolean forEach(Identifier id, ResourceManager manager, Consumer<Reader> consumer) {
        return manager.getResourceStack(id).stream().mapToInt(res -> {
            try (Reader stream = new InputStreamReader(res.open())) {
                consumer.accept(stream);
                return 1;
            } catch (Exception e) {
                PresenceFootsteps.logger.error("Error encountered loading resource " + id + " from pack" + res.sourcePackId(), e);
                return 0;
            }
        }).sum() > 0;
    }

    static <T> Stream<T> load(Identifier id, ResourceManager manager, Function<JsonObject, T> reader) {
        return load(id, manager.getResourceStack(id).stream(), reader);
    }

    static <T> Stream<T> load(Identifier id, Stream<Resource> resources, Function<JsonObject, T> reader) {
        return resources.map(res -> {
            try (JsonReader stream = new JsonReader(new InputStreamReader(res.open()))) {
                return reader.apply(Streams.parse(stream).getAsJsonObject());
            } catch (Exception e) {
                PresenceFootsteps.logger.error("Error encountered loading resource " + id + " from pack" + res.sourcePackId(), e);
                return (T)null;
            }
        }).filter(Objects::nonNull);
    }
    static <T> Map<Identifier, T> loadAll(Identifier directory, ResourceManager manager, Codec<T> codec) {
        //? if >1.21.1 {
        var listener = new SimpleJsonResourceReloadListener<T>(codec, FileToIdConverter.json(directory.getPath())) {
            @Override
            public Map<Identifier, T> prepare(ResourceManager manager, ProfilerFiller profiler) {
                return super.prepare(manager, profiler);
            }

            @Override
            protected void apply(Map<Identifier, T> resources, ResourceManager manager, ProfilerFiller profiler) {
                throw new UnsupportedOperationException("This listener only prepares resources");
            }
        };
        return listener.prepare(manager, Profiler.get());
        //?} else {
        /*var finder = FileToIdConverter.json(directory.getPath());
        Map<Identifier, T> decoded = new HashMap<>();
        finder.listMatchingResources(manager).forEach((file, resource) -> {
            Identifier id = finder.fileToId(file);
            try (JsonReader reader = new JsonReader(resource.openAsReader())) {
                // JsonParser.parseReader forces lenient parsing on this Gson version.
                var json = Streams.parse(reader);
                if (reader.peek() != JsonToken.END_DOCUMENT) {
                    throw new JsonSyntaxException("Did not consume the entire document");
                }
                var result = codec.parse(JsonOps.INSTANCE, json);
                result.error().ifPresent(error -> PresenceFootsteps.logger.error("Failed to parse {} from {}: {}", id, file, error.message()));
                result.result().ifPresent(value -> decoded.put(id, value));
            } catch (Exception e) {
                PresenceFootsteps.logger.error("Failed to parse {} from {}", id, file, e);
            }
        });
        return decoded;*/
        //?}
    }

    @SuppressWarnings("unchecked")
    static <T, K, V> Map<K, V> loadDir(FileToIdConverter finder, ResourceManager manager,
            Function<JsonObject, T> reader,
            Function<Identifier, @Nullable K> keyMapper,
            Function<Stream<T>, @Nullable V> valueMapper) {
        return Map.ofEntries(finder.listMatchingResourceStacks(manager).entrySet().stream()
                .map(entry -> {
                    K k = keyMapper.apply(entry.getKey());
                    if (k == null) {
                        return null;
                    }
                    V v = valueMapper.apply(load(entry.getKey(), entry.getValue().stream(), reader));
                    return v == null ? null : Map.entry(k, v);
                })
                .filter(Objects::nonNull)
                .toArray(Map.Entry[]::new));
    }
}
