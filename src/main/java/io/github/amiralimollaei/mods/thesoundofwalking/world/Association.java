package io.github.amiralimollaei.mods.thesoundofwalking.world;

import java.util.Objects;

import org.jetbrains.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;


public record Association (
        BlockState state,
        BlockPos pos,
        @Nullable LivingEntity source,
        boolean forcePlay,

        SoundsKey dry,
        SoundsKey wet,
        SoundsKey foliage,
        SoundsKey groundCover,
        int groundCoverSegments,
        @Nullable SoundType groundCoverVanillaSound
) {
    public static final Association NOT_EMITTER = new Association(Blocks.AIR.defaultBlockState(), BlockPos.ZERO, null, false,
            SoundsKey.NON_EMITTER, SoundsKey.NON_EMITTER, SoundsKey.NON_EMITTER, SoundsKey.UNASSIGNED, 0, null);

    public static Association of(BlockState state, BlockPos pos, LivingEntity source, boolean forcePlay, SoundsKey dry, SoundsKey wet, SoundsKey foliage) {
        return of(state, pos, source, forcePlay, dry, wet, foliage, SoundsKey.UNASSIGNED, 0, null);
    }

    static Association of(BlockState state, BlockPos pos, LivingEntity source, boolean forcePlay, SoundsKey dry, SoundsKey wet,
                          SoundsKey foliage, SoundsKey groundCover, int groundCoverSegments, @Nullable SoundType groundCoverVanillaSound) {
        if (dry.isSilent() && wet.isSilent() && foliage.isSilent() && groundCoverSegments == 0) {
            return NOT_EMITTER;
        }
        return new Association(state, pos.immutable(), source, forcePlay, dry, wet, foliage,
                groundCover, groundCoverSegments, groundCoverVanillaSound);
    }

    public boolean isResult() {
        return dry.isResult() || wet.isResult() || foliage.isResult() || groundCoverSegments > 0;
    }

    public boolean isSilent() {
        return this == NOT_EMITTER || (state.isAir() && !forcePlay);
    }

    public boolean dataEquals(Association other) {
        return Objects.equals(dry, other.dry)
                && Objects.equals(groundCover, other.groundCover)
                && groundCoverSegments == other.groundCoverSegments
                && groundCoverVanillaSound == other.groundCoverVanillaSound;
    }
}
