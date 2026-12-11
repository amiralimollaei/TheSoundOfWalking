package io.github.amiralimollaei.mods.thesoundofwalking.hud.impl;

import io.github.amiralimollaei.mods.thesoundofwalking.ModMetadata;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.api.DerivedBlock;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.FactGroup;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.FactGroup.LegacyColumn;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.IDebugFactCollector;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.IDebugScreenEntry;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.Isolator;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSounds;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Lookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.PrimitiveLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class WalkingDebugScreenEntry implements IDebugScreenEntry {
    public static final String KEY = "hud";

    private static final FactGroup STATUS = group("status", ModMetadata.NAME, LegacyColumn.GAME);
    private static final FactGroup TARGET_BLOCK = group("target_block", "Targeted Block Sounds", LegacyColumn.SYSTEM);
    private static final FactGroup TARGET_ENTITY = group("target_entity", "Targeted Entity Sounds", LegacyColumn.SYSTEM);

    private static FactGroup group(String path, String title, LegacyColumn column) {
        return new FactGroup(Identifier.fromNamespaceAndPath(ModMetadata.ID, path), Component.literal(title), column);
    }

    private static void collectStatusLines(IDebugFactCollector collector, Minecraft client, SoundEngine engine, Isolator isolator) {
        collector.addFactToGroup(STATUS, "Version", ModMetadata.VERSION);
        collector.addFactToGroup(STATUS, "Running", Boolean.toString(engine.isRunning(client)));
        if (engine.getConfig().getLocomotion() == Locomotion.NONE) {
            collector.addFactToGroup(STATUS, "Detected Stepping Mode", Locomotion.forPlayer(client.player, Locomotion.NONE).name());
        }
        collector.addFactToGroup(STATUS, "Substrates Loaded",
                isolator.globalBlocks().getSubstrates().size() + " block, "
                + isolator.primitives().getSubstrates().size() + " primitive, "
                + isolator.golems().getSubstrates().size() + " golem");
        collector.addFactToGroup(STATUS, "Has Resource Pack", Boolean.toString(engine.hasData()));
    }

    private static void collectBlockLines(IDebugFactCollector collector, Level level, BlockHitResult blockHit, Isolator isolator) {
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        BlockState base = DerivedBlock.getBaseOf(state);
        if (!base.isAir()) {
            collector.addFactToGroup(TARGET_BLOCK, "Base Block", BuiltInRegistries.BLOCK.getKey(base.getBlock()).toString());
        }

        var soundSet = BlockSounds.get(state, level);
        collector.addFactToGroup(TARGET_BLOCK, "Primitive Key", PrimitiveLookup.getKey(soundSet));
        collector.addFactToGroup(TARGET_BLOCK, "Surface Condition", surfaceCondition(level, pos.above(), state));
        collectStepSounds(collector, TARGET_BLOCK, "Block Step Sound", isolator.globalBlocks(), state);

        var stepSound = BlockSounds.stepSound(soundSet);
        if (stepSound != null) {
            collectStepSounds(collector, TARGET_BLOCK, "Primitive Step Sound", isolator.primitives(), stepSound);
        }
    }

    private static String surfaceCondition(Level level, BlockPos above, BlockState state) {
        var fluidAbove = level.getFluidState(above);
        if (fluidAbove.is(FluidTags.LAVA)) {
            return "LAVA";
        }
        if (fluidAbove.is(FluidTags.WATER) || state.getFluidState().is(FluidTags.WATER) || level.isRainingAt(above)) {
            return "WET";
        }
        //~ if >1.21.1 'getPrecipitationAt(above)' -> 'getPrecipitationAt(above, level.getSeaLevel())'
        boolean hasRain = level.isRaining() && level.getBiome(above).value().getPrecipitationAt(above, level.getSeaLevel()) == Biome.Precipitation.RAIN;
        return hasRain ? "SHELTERED" : "DRY";
    }

    private static void collectEntityLines(IDebugFactCollector collector, EntityHitResult hit, Isolator isolator) {
        var entity = hit.getEntity();
        collector.addFactToGroup(TARGET_ENTITY, "Step Mode", String.valueOf(isolator.locomotions().lookup(entity)));
        collectStepSounds(collector, TARGET_ENTITY, "Golem Step Sound", isolator.golems(), entity.getType());
    }

    private static <T> void collectStepSounds(IDebugFactCollector collector, FactGroup group, String name, Lookup<T> lookup, T target) {
        for (String substrate : lookup.getSubstrates()) {
            SoundsKey sound = lookup.getAssociation(target, substrate);
            if (sound.isResult()) {
                collector.addFactToGroup(group, substrate.isEmpty() ? name : name + " (" + substrate + ")", sound.raw());
            }
        }
    }

    @Override
    public String getKey() {
        return KEY;
    }

    @Override
    public void collect(IDebugFactCollector collector) {
        Minecraft client = Minecraft.getInstance();
        var engine = TheSoundOfWalking.getInstance().getEngine();
        var isolator = engine.getIsolator();
        collectStatusLines(collector, client, engine, isolator);
        collectTargetLines(collector, client, isolator);
    }

    private static void collectTargetLines(IDebugFactCollector collector, Minecraft client, Isolator isolator) {
        Level clientLevel = client.level;
        if (clientLevel == null) {
            return;
        }
        if (client.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            collectBlockLines(collector, clientLevel, block, isolator);
        } else if (client.hitResult instanceof EntityHitResult entity) {
            collectEntityLines(collector, entity, isolator);
        }
    }
}
