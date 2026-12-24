package io.github.amiralimollaei.mods.thesoundofwalking.api;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.Optional;

public interface SubLevelExtension {
    Optional<BlockState> getBlockStateAt(Entity entity, BlockPos pos);
    Optional<Boolean> checkCollision(Level world, BlockState state, BlockPos pos, AABB collider);
}
