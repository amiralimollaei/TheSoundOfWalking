package io.github.amiralimollaei.mods.thesoundofwalking.world;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import org.jetbrains.annotations.NotNull;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
//? if >=26.4-* {
/*import net.minecraft.world.level.block.sounds.BlockSoundSets;*/
//?} else {
import net.minecraft.sounds.SoundEvents;
//?}
import net.minecraft.util.Util;
import net.minecraft.world.level.block.Block;

public class HeuristicStateLookup {
    private final Function<Block, Optional<Block>> leafBlockCache = Util.memoize(block -> Stream.of(BuiltInRegistries.BLOCK.getKey(block).getPath())
        .flatMap(id -> Arrays.stream(id.split("_")))
        .flatMap(part -> BuiltInRegistries.BLOCK.getOptional(Identifier.parse(part + "_leaves")).stream())
        .findFirst());

    @NotNull
    public Block getMostSimilar(Block block, Block fallback) {
        var state = block.defaultBlockState();
        //? if >=26.4-* {
        /*if (state.getSounds().orElse(null) == BlockSoundSets.GRASS) {*/
        //?} else {
        if (state.getSoundType().getStepSound() == SoundEvents.GRASS_STEP) {
        //?}
            return leafBlockCache.apply(block).orElse(fallback);
        }
        return fallback;
    }
}
