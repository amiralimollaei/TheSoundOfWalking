package io.github.amiralimollaei.mods.thesoundofwalking.world;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class BlockSounds {
    private BlockSounds() {}

    public static SoundType get(BlockState state, @Nullable LevelReader level) {
        //? if >=26.4-* {
        /*return level == null ? BlockSoundSet.EMPTY : state.getSounds(level);*/
        //?} else {
        return state.getSoundType();
        //?}
    }

    @Nullable
    public static SoundEvent stepSound(SoundType sounds) {
        //? if >=26.4-* {
        /*var step = sounds.stepSound().orElse(null);
        return step == null ? null : step.value();*/
        //?} else {
        return sounds.getStepSound();
        //?}
    }

    public static float volume(SoundType sounds) {
        //~ if >=26.4-* 'getVolume()' -> 'volume()'
        return sounds.getVolume();
    }

    public static float pitch(SoundType sounds) {
        //~ if >=26.4-* 'getPitch()' -> 'pitch()'
        return sounds.getPitch();
    }
}
