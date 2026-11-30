package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.api.DerivedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;


@Mixin(Block.class)
abstract class MAbstractBlock extends BlockBehaviour implements DerivedBlock {
    MAbstractBlock() { super(null); }

    @Override
    public BlockState theSoundOfWalking$getBaseBlockState() {
        Block baseBlock = ((DerivedBlock.Settings)properties).theSoundOfWalking$getBaseBlock();
        if (baseBlock == null) {
            baseBlock = TheSoundOfWalking.getInstance().getEngine().getIsolator().heuristics().getMostSimilar((Block)(Object)this, Blocks.AIR);
        }
        return baseBlock.defaultBlockState();
    }
}

@Mixin(StairBlock.class)
abstract class MStairsBlock implements DerivedBlock {
    @Accessor("baseState")
    @Override
    public abstract BlockState theSoundOfWalking$getBaseBlockState();
}

@Mixin(BlockBehaviour.Properties.class)
abstract class MBlockSettings implements DerivedBlock.Settings {
    @Unique
    @Nullable
    private Block baseBlock;

    @Override
    public void theSoundOfWalking$setBaseBlock(Block baseBlock) {
        this.baseBlock = baseBlock;
    }

    @Override
    @Nullable
    public Block theSoundOfWalking$getBaseBlock() {
        return baseBlock;
    }

    @Inject(method = "ofLegacyCopy", at = @At("RETURN"))
    private static void onCopy(BlockBehaviour block, CallbackInfoReturnable<BlockBehaviour.Properties> info) {
        if (block instanceof Block b) {
            ((DerivedBlock.Settings)info.getReturnValue()).theSoundOfWalking$setBaseBlock(b);
        }
    }
}
