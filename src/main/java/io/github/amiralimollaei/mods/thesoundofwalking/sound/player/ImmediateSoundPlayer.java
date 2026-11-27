package eu.ha3.presencefootsteps.sound.player;

import java.util.Random;

import com.google.gson.JsonObject;

import eu.ha3.presencefootsteps.sound.Isolator;
import eu.ha3.presencefootsteps.sound.pack.LegacySoundPack;
import eu.ha3.presencefootsteps.sound.pack.SoundPack;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import eu.ha3.presencefootsteps.sound.Options;
import eu.ha3.presencefootsteps.sound.SoundEngine;
import eu.ha3.presencefootsteps.sound.StepSoundSource;
import eu.ha3.presencefootsteps.sound.generator.StepSoundGenerator;

/**
 * A Library that can also play sounds and default footsteps.
 *
 * @author Hurry
 */
public final class ImmediateSoundPlayer implements SoundPlayer {
    private final Random random = new Random();
    private final SoundEngine engine;
    private final SoundFallbacks fallbacks = new SoundFallbacks();

    public ImmediateSoundPlayer(SoundEngine engine) {
        this.engine = engine;
    }

    public void loadFallbacks(SoundPack pack) {
        fallbacks.load(pack);
    }

    public boolean canPlay(String name, SoundManager manager) {
        return fallbacks.canPlay(name, manager);
    }

    public JsonObject missingSoundReport(Isolator isolator, SoundManager manager) {
        return new MissingSoundReport(fallbacks, manager).collect(isolator);
    }

    @Override
    public Random getRNG() {
        return random;
    }

    @Override
    public void playSound(LivingEntity location, String soundName, float volume, float pitch, Options options) {
        volume *= options.getOrDefault("volume_percentage", 1F);
        pitch *= options.getOrDefault("pitch_percentage", 1F);

        Minecraft mc = Minecraft.getInstance();
        //? if >=26.2 {
        double distance = mc.gameRenderer.mainCamera().position().distanceToSqr(location.position());
        //?} else if >1.21.1 {
        /*double distance = mc.gameRenderer.getMainCamera().position().distanceToSqr(location.position());*/
        //?} else {
        /*double distance = mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(location.position());*/
        //?}

        volume *= engine.getVolumeForSource(location);
        pitch /= ((PlayerUtil.getScale(location) - 1) * 0.6F) + 1;

        StepSoundGenerator generator = ((StepSoundSource) location).getStepGenerator(engine).orElse(null);
        if (generator != null) {
            //~ if >1.21.1 getTimer -> getDeltaTracker
            float tickDelta = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            volume *= generator.getLocalVolume(tickDelta);
            pitch *= generator.getLocalPitch(tickDelta);
        }

        var manager = mc.getSoundManager();
        Identifier requested = fallbacks.soundId(soundName, PlayerUtil.isClientPlayer(location));
        if (requested == null) {
            return;
        }
        Identifier soundId = fallbacks.resolve(requested, manager);
        SimpleSoundInstance sound = new UncappedSoundInstance(soundId, volume, pitch, location);

        if (distance > 100) {
            manager.playDelayed(sound, (int) Math.floor(Math.sqrt(distance) / 2));
        } else {
            manager.play(sound);
        }
    }

    public static class UncappedSoundInstance extends SimpleSoundInstance {
        public UncappedSoundInstance(Identifier soundId, float volume, float pitch, Entity entity) {
            super(soundId,
                    entity.getSoundSource(),
                    volume, pitch, SoundInstance.createUnseededRandom(), false, 0,
                    SoundInstance.Attenuation.LINEAR,
                    entity.getX(),
                    entity.getY(),
                    entity.getZ(),
                    false);
        }

        public float getMaxVolume() {
            return 3;
        }
    }
}
