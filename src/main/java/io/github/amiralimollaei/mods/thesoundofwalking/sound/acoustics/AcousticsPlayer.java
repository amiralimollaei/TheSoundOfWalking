package io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.Options;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.State;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.SoundPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Multiversion;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Association;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSounds;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

public class AcousticsPlayer implements AcousticLibrary {

    private final Map<String, Acoustic> acoustics = new Object2ObjectOpenHashMap<>();

    private final SoundPlayer soundPlayer;

    public AcousticsPlayer(SoundPlayer soundPlayer) {
        this.soundPlayer = soundPlayer;
    }

    @Override
    public void addAcoustic(String name, Acoustic acoustic) {
        if (acoustics.put(name, acoustic) != null) {
            TheSoundOfWalking.logger.info("Duplicate acoustic: {}", name);
        }
    }

    @Override
    public void forEachSound(Set<String> names, BiConsumer<String, String> consumer) {
        State[] events = State.values();
        var sounds = new HashSet<String>();
        for (String name : names) {
            Acoustic acoustic = acoustics.get(name);
            if (acoustic == null) {
                continue;
            }
            for (State event : events) {
                acoustic.forEachSound(event, sounds::add);
            }
            sounds.forEach(sound -> consumer.accept(name, sound));
            sounds.clear();
        }
    }

    @Override
    public void playStep(Association association, State event, Options options) {
        if (association.isSilent()) {
            return;
        }

        if (association.dry().isResult() && !association.dry().isVanilla()) {
            playAcoustic(association.source(), association.dry(), event, options);
        } else {
            playVanillaStep(association, options);
        }

        int segments = association.groundCoverSegments();
        if (segments >= 4 || (segments > 0 && soundPlayer.getRNG().nextInt(4) < segments)) {
            SoundType vanillaSound = association.groundCoverVanillaSound();
            if (vanillaSound == null) {
                playAcoustic(association.source(), association.groundCover(), event, options);
            } else {
                playVanillaStep(association.source(), vanillaSound, options);
            }
        }

        if (association.wet().isEmitter() && Options.WET_VOLUME_OPTIONS.get("volume_percentage") > 0.1F) {
            playAcoustic(association.source(), association.wet(), event, options.and(Options.WET_VOLUME_OPTIONS));
        }

        if (association.foliage().isEmitter() && Options.FOLIAGE_VOLUME_OPTIONS.get("volume_percentage") > 0.1F) {
            playAcoustic(association.source(), association.foliage(), event, options.and(Options.FOLIAGE_VOLUME_OPTIONS));
        }
    }

    @SuppressWarnings("deprecation")
    private void playVanillaStep(Association association, Options options) {
        if (association.state().liquid() || association.source() == null) {
            return;
        }
        var level = association.source().level();
        BlockState above = level.getBlockState(association.pos().above());
        var soundType = BlockSounds.get(above.is(Blocks.SNOW) ? above : association.state(), level);

        playVanillaStep(association.source(), soundType, options);
    }

    private void playVanillaStep(LivingEntity source, SoundType soundType, Options options) {
        var step = BlockSounds.stepSound(soundType);
        if (step == null) {
            return;
        }
        soundPlayer.playSound(source,
                Multiversion.soundId(step).toString(),
                BlockSounds.volume(soundType) * 0.15F,
                BlockSounds.pitch(soundType),
                options
        );
    }

    @Override
    public boolean playAcoustic(LivingEntity location, SoundsKey sounds, State event, Options inputOptions) {
        boolean handled = false;
        for (String acousticName : sounds.names()) {
            Acoustic acoustic = acoustics.get(acousticName);
            if (acoustic == null) {
                TheSoundOfWalking.logger.warn("Tried to play a missing acoustic: {}", acousticName);
            } else {
                acoustic.playSound(soundPlayer, location, event, inputOptions);
                handled = true;
            }
        }
        return handled;
    }

    @Override
    public void think(@Nullable Level level, boolean playSounds) {
        soundPlayer.think(level, playSounds);
    }
}