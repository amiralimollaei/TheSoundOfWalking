package io.github.amiralimollaei.mods.thesoundofwalking.sound.player;

import java.util.List;
import java.util.Random;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.Options;
import io.github.amiralimollaei.mods.thesoundofwalking.util.MathUtil;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class DelayedSoundPlayer implements SoundPlayer {
    private static final boolean USING_LATENESS = true;
    private static final boolean USING_EARLINESS = true;

    private static final float LATENESS_THRESHOLD = 1.5F;

    private static final double EARLINESS_THRESHOLD_POW = 0.75D;

    private final List<PendingSound> pending = new ObjectArrayList<>();

    private final SoundPlayer immediate;

    private @Nullable Level level;
    private long nextPlayTime = Long.MAX_VALUE;
    private long currentTime;

    public DelayedSoundPlayer(SoundPlayer immediate) {
        this.immediate = immediate;
    }

    @Override
    public Random getRNG() {
        return immediate.getRNG();
    }

    @Override
    public void playSound(LivingEntity location, String soundName, float volume, float pitch, Options options) {
        if (!options.containsKey("delay_min") || !options.containsKey("delay_max")) {
            immediate.playSound(location, soundName, volume, pitch, options);
            return;
        }
        if (location.isRemoved()) {
            return;
        }
        resetForLevel(location.level());
        pending.add(new PendingSound(location, soundName, volume, pitch, options));
    }

    @Override
    public void think(@Nullable Level level, boolean playSounds) {
        resetForLevel(level);
        if (!playSounds || pending.isEmpty()) {
            return;
        }

        currentTime = System.currentTimeMillis();

        if (currentTime < nextPlayTime) {
            return;
        }

        nextPlayTime = Long.MAX_VALUE;

        pending.removeIf(PendingSound::tick);
    }

    private void resetForLevel(@Nullable Level level) {
        if (this.level != level) {
            pending.clear();
            nextPlayTime = Long.MAX_VALUE;
            this.level = level;
        }
    }

    private class PendingSound {
        private final LivingEntity location;

        private final String soundName;
        private final Options options;

        private final float volume;
        private final float pitch;

        private final long timeToPlay;
        private final long maximum;

        public PendingSound(LivingEntity location, String soundName, float volume, float pitch, Options options) {
            this.location = location;
            this.soundName = soundName;
            this.volume = volume;
            this.pitch = pitch;
            this.options = options;
            maximum = options.containsKey("skippable") ? -1L : (long)options.get("delay_max");
            timeToPlay = System.currentTimeMillis() + MathUtil.randAB(getRNG(),
                    (long)options.get("delay_min"),
                    (long)options.get("delay_max")
            );
            nextPlayTime = Math.min(nextPlayTime, timeToPlay);
        }

        public boolean tick() {
            if (location.isRemoved() || location.level() != level) {
                return true;
            }
            return switch (nextState(currentTime)) {
                case PLAYING -> {
                    immediate.playSound(location, soundName, volume, pitch, options);
                    yield true;
                }
                case SKIPPING -> true;
                default -> {
                    nextPlayTime = Math.min(nextPlayTime, timeToPlay);
                    yield false;
                }
            };
        }

        private State nextState(long time) {
            if (time >= timeToPlay || USING_EARLINESS && time >= timeToPlay - Math.pow(maximum, EARLINESS_THRESHOLD_POW)) {
                if (USING_EARLINESS && time < timeToPlay) {
                    TheSoundOfWalking.logger.debug("Playing early sound (early by {}ms, tolerance is {}", timeToPlay - time, Math.pow(maximum, EARLINESS_THRESHOLD_POW));
                }

                long lateness = time - timeToPlay;

                if (!USING_LATENESS
                        || maximum < 0
                        || lateness <= maximum / LATENESS_THRESHOLD) {
                    return State.PLAYING;
                }

                TheSoundOfWalking.logger.debug("Skipped late sound (late by {}ms, tolerance is {}ms)", lateness, maximum / LATENESS_THRESHOLD);

                return State.SKIPPING;
            }

            return State.PENDING;
        }
    }

    enum State {
        PENDING,
        PLAYING,
        SKIPPING
    }
}
