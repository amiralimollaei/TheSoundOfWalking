package io.github.amiralimollaei.mods.thesoundofwalking.api;

import org.jetbrains.annotations.Nullable;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public interface DerivedBlock {
    static BlockState getBaseOf(BlockState state) {
        return ((DerivedBlock)state.getBlock()).theSoundOfWalking$getBaseBlockState();
    }

    BlockState theSoundOfWalking$getBaseBlockState();

    interface Settings {
        @Nullable
        Block theSoundOfWalking$getBaseBlock();

        void theSoundOfWalking$setBaseBlock(Block block);
    }
}
