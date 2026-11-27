package io.github.amiralimollaei.mods.thesoundofwalking.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public interface ContraptionCollidable {
    BlockState getCollidedStateAt(BlockPos pos);
}
