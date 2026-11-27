package io.github.amiralimollaei.mods.thesoundofwalking.sound.player;

import java.util.Random;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.Options;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public interface SoundPlayer {
    /**
     * Plays a sound.
     */
    void playSound(LivingEntity location, String soundName, float volume, float pitch, Options options);

    /**
     * Returns a random number generator.
     */
    Random getRNG();

    default void think(@Nullable Level level, boolean playSounds) { }
}
