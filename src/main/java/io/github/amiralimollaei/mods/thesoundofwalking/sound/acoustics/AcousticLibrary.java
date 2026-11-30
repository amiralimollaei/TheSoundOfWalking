package io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics;

import java.util.Set;
import java.util.function.BiConsumer;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.Options;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.State;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Association;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface AcousticLibrary {
    /**
     * Adds an acoustic to the library.
     */
    void addAcoustic(String name, Acoustic acoustic);

    void forEachSound(Set<String> names, BiConsumer<String, String> consumer);

    void playStep(Association association, State eventType, Options options);

    boolean playAcoustic(LivingEntity location, SoundsKey acousticName, State event, Options options);

    void think(@Nullable Level level, boolean playSounds);
}