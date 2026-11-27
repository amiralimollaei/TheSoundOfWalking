package io.github.amiralimollaei.mods.thesoundofwalking.sound.pack;

import java.io.Reader;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;

public interface SoundPack {
    Stream<? extends ConfigLayer> config(Identifier id);

    default <T> Stream<T> configObjects(Identifier id, Function<JsonObject, T> decoder) {
        return config(id).map(layer -> layer.object(decoder)).filter(Objects::nonNull);
    }

    Stream<Preset> presets();

    void forEachEntityMap(BiConsumer<Identifier, Stream<? extends ConfigLayer>> consumer);

    default SoundEvents soundEvents() {
        return SoundEvents.NATIVE;
    }

    interface ConfigLayer {
        boolean read(Consumer<Reader> consumer);

        @Nullable
        <T> T object(Function<JsonObject, T> reader);

        @Nullable
        <T> T decode(Codec<T> codec);
    }

    record Preset(String name, Acoustic acoustic, boolean allowMissingSoundsOnFirstDefinition) { }

    interface SoundEvents {
        SoundEvents NATIVE = new SoundEvents() {};
        Identifier SILENCE = Identifier.parse("minecraft:intentionally_empty");

        default Identifier preferred(Identifier requested, boolean local) {
            return requested;
        }

        @Nullable
        default Identifier fallbackAlias(Identifier requested) {
            return null;
        }

        static String namespace(boolean local) {
            return local ? TheSoundOfWalking.MOD_ID : TheSoundOfWalking.MOD_ID + "_mono";
        }

        static boolean isPlayable(Identifier id, SoundManager manager) {
            if (SILENCE.equals(id)) {
                return true;
            }
            var event = manager.getSoundEvent(id);
            return event != null && event.getWeight() > 0;
        }
    }
}
