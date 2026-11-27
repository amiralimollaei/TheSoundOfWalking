package io.github.amiralimollaei.mods.thesoundofwalking.util;

import java.io.IOException;
import java.io.Reader;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.internal.Streams;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;

import io.github.amiralimollaei.mods.thesoundofwalking.PresenceFootsteps;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.SoundPack.ConfigLayer;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

public interface ResourceUtils {
    static Stream<Layer> layers(ResourceManager manager, Identifier id) {
        return manager.getResourceStack(id).stream().map(resource -> new Layer(id, resource));
    }

    static boolean forEach(Identifier id, ResourceManager manager, Consumer<Reader> consumer) {
        return layers(manager, id).mapToInt(layer -> layer.read(consumer) ? 1 : 0).sum() > 0;
    }

    record Layer(Identifier id, Resource resource) implements ConfigLayer {
        @Override
        public boolean read(Consumer<Reader> consumer) {
            return withReader(reader -> {
                consumer.accept(reader);
                return true;
            }) != null;
        }

        @Override
        public <T> T object(Function<JsonObject, T> reader) {
            return decode(json -> reader.apply(json.getAsJsonObject()));
        }

        @Override
        public <T> T decode(Codec<T> codec) {
            return decode(json -> codec.parse(JsonOps.INSTANCE, json).getOrThrow());
        }

        private <T> T decode(Function<JsonElement, T> reader) {
            return withReader(input -> {
                JsonReader stream = new JsonReader(input);
                JsonElement json = Streams.parse(stream);
                if (stream.peek() != JsonToken.END_DOCUMENT) {
                    throw new JsonParseException("Trailing data");
                }
                return reader.apply(json);
            });
        }

        private <T> T withReader(ReaderFunction<T> reader) {
            try (Reader stream = resource.openAsReader()) {
                return reader.read(stream);
            } catch (Exception e) {
                PresenceFootsteps.logger.error("Error encountered loading resource {} from pack: {}", id, resource.sourcePackId(), e);
                return null;
            }
        }

        @FunctionalInterface
        private interface ReaderFunction<T> {
            T read(Reader reader) throws IOException;
        }
    }
}
