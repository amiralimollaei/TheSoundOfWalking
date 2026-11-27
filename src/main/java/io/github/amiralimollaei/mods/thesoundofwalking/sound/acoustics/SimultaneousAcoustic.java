package io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.Options;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.State;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.SoundPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * An acoustic that plays multiple other acoustics all at the same time.
 *
 * @author Hurry
 */
record SimultaneousAcoustic(List<Acoustic> acoustics) implements Acoustic {
    public static final Codec<SimultaneousAcoustic> CODEC = Acoustic.CODEC.listOf().xmap(SimultaneousAcoustic::new, SimultaneousAcoustic::acoustics);
    public static final MapCodec<SimultaneousAcoustic> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Acoustic.CODEC.listOf().fieldOf("acoustics").forGetter(SimultaneousAcoustic::acoustics)
    ).apply(i, SimultaneousAcoustic::new));

    @SuppressWarnings("deprecation")
    @Deprecated
    static final Serializer FACTORY = (json, context) -> new SimultaneousAcoustic(
            (json.isJsonArray() ? json.getAsJsonArray() : json.getAsJsonObject().getAsJsonArray("array")).asList()
            .stream()
            .map(i -> Acoustic.read(context, i))
            .toList()
    );

    @Override
    public String type() {
        return Acoustic.SIMULTANEOUS;
    }

    @Override
    public void playSound(SoundPlayer player, LivingEntity location, State event, Options inputOptions) {
        acoustics.forEach(acoustic -> acoustic.playSound(player, location, event, inputOptions));
    }

    @Override
    public void forEachSound(State event, Consumer<String> consumer) {
        acoustics.forEach(acoustic -> acoustic.forEachSound(event, consumer));
    }
}