package io.github.amiralimollaei.mods.thesoundofwalking;

import java.util.*;

import org.jetbrains.annotations.Nullable;

import io.github.amiralimollaei.mods.thesoundofwalking.api.DerivedBlock;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSounds;
import io.github.amiralimollaei.mods.thesoundofwalking.world.PrimitiveLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.SoundsKey;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
//? if >1.21.1 {
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
//? if >=26.4-* {
/*import net.minecraft.client.gui.components.debug.DebugGroups;*/
//?} else {
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
//?}
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
//?}
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

//? if >1.21.1 {
public class WalkingDebugHud implements DebugScreenEntry {
//?} else {
/*public class WalkingDebugHud {*/
//?}
    public static final Identifier ID = TheSoundOfWalking.id("hud");

    private final SoundEngine engine;

    WalkingDebugHud(SoundEngine engine) {
        this.engine = engine;
    }

    //? if >1.21.1 {
    @Override
    public boolean isAllowed(boolean reducedDebugInfo) {
        return true;
    }

    @Override
    public void display(DebugScreenDisplayer finalList, @Nullable Level world, @Nullable LevelChunk clientChunk, @Nullable LevelChunk chunk) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.4-* {
        /*finalList.addToGroup(DebugGroups.MISC, statusLines(client));*/
        //?} else {
        finalList.addToGroup(DebugScreenEntries.SOUND_MOOD, statusLines(client));
        //?}
        Level clientLevel = client.level;
        if (clientLevel == null) {
            return;
        }
        if (client.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            //? if >=26.4-* {
            /*finalList.addToGroup(DebugGroups.LOOKING_AT_BLOCK, blockLines(clientLevel, block));*/
            //?} else {
            //~ if >=26.1 'LOOKING_AT_BLOCK,' -> 'LOOKING_AT_BLOCK_STATE,'
            finalList.addToGroup(DebugScreenEntries.LOOKING_AT_BLOCK_STATE, blockLines(clientLevel, block));
            //?}
        } else if (client.hitResult instanceof EntityHitResult entity) {
            //? if >=26.4-* {
            /*finalList.addToGroup(DebugGroups.LOOKING_AT_ENTITY, entityLines(entity));*/
            //?} else {
            finalList.addToGroup(DebugScreenEntries.LOOKING_AT_ENTITY, entityLines(entity));
            //?}
        }
    }
    //?} else {
    /*public void appendTargetLines(Minecraft client, List<String> lines) {
        Level clientLevel = client.level;
        if (clientLevel == null) {
            return;
        }
        if (client.hitResult instanceof BlockHitResult block && block.getType() == HitResult.Type.BLOCK) {
            lines.addAll(blockLines(clientLevel, block));
        } else if (client.hitResult instanceof EntityHitResult entity) {
            lines.addAll(entityLines(entity));
        }
    }*/
    //?}

    public List<String> statusLines(Minecraft client) {
        WalkingConfig config = engine.getConfig();

        return List.of(
                "",
                ChatFormatting.UNDERLINE + ModMetadata.NAME + " " + ModMetadata.VERSION,
                String.format("Enabled: %s, Multiplayer: %s, Running: %s", config.getEnabled(), config.getEnabledMP(), engine.isRunning(client)),
                String.format("Volume: Global[G: %.0f%%, W: %.0f%%, F: %.0f%%]",
                        config.getGlobalVolume() * 100F,
                        config.getWetSoundsVolume() * 100F,
                        config.getFoliageSoundsVolume() * 100F
                ),
                String.format("Entities[H: %.0f%%, P: %.0f%%], Players[U: %.0f%%, T: %.0f%% ]",
                        config.getHostileEntitiesVolume() * 100F,
                        config.getPassiveEntitiesVolume() * 100F,
                        config.getClientPlayerVolume() * 100F,
                        config.getOtherPlayerVolume() * 100F
                ),
                String.format("Stepping Mode: %s, Targeting Mode: %s, Footwear: %s", config.getLocomotion() == Locomotion.NONE
                        ? String.format("AUTO (%sDETECTED %s%s)", ChatFormatting.BOLD, Locomotion.forPlayer(client.player, Locomotion.NONE), ChatFormatting.RESET)
                        : config.getLocomotion(), config.getEntitySelector(), config.getEnabledFootwear()),
                String.format("Data Loaded: B%s P%s G%s",
                        engine.getIsolator().globalBlocks().getSubstrates().size(),
                        engine.getIsolator().primitives().getSubstrates().size(),
                        engine.getIsolator().golems().getSubstrates().size()
                ),
                String.format("Has Resource Pack: %s%s", engine.hasData() ? ChatFormatting.GREEN : ChatFormatting.RED, engine.hasData())
        );
    }

    private List<String> blockLines(Level level, BlockHitResult blockHit) {
        BlockPos pos = blockHit.getBlockPos();
        BlockState state = level.getBlockState(pos);
        BlockPos above = pos.above();
        BlockState base = DerivedBlock.getBaseOf(state);
        //~ if >1.21.1 'getPrecipitationAt(above)' -> 'getPrecipitationAt(above, level.getSeaLevel())'
        boolean hasRain = level.isRaining() && level.getBiome(above).value().getPrecipitationAt(above, level.getSeaLevel()) == Biome.Precipitation.RAIN;
        boolean hasLava = level.getFluidState(above).is(FluidTags.LAVA);
        boolean hasWater = level.isRainingAt(above) || state.getFluidState().is(FluidTags.WATER)
                || level.getFluidState(above).is(FluidTags.WATER);

        List<String> lines = new ArrayList<>();
        lines.add("");
        lines.add(ChatFormatting.UNDERLINE + "Targeted Block Sounds Like");
        if (!base.isAir()) {
            lines.add(BuiltInRegistries.BLOCK.getKey(base.getBlock()).toString());
        }
        var soundSet = BlockSounds.get(state, level);
        lines.add(String.format(Locale.ENGLISH, "Primitive Key: %s", PrimitiveLookup.getKey(soundSet)));
        lines.add("Surface Condition: " + (hasLava ? ChatFormatting.RED + "LAVA"
                : hasWater ? ChatFormatting.BLUE + "WET"
                : hasRain ? ChatFormatting.GRAY + "SHELTERED" : ChatFormatting.GRAY + "DRY"));
        lines.addAll(renderSoundList("Step Sounds[B]", engine.getIsolator().globalBlocks().getAssociations(state)));
        var stepSound = BlockSounds.stepSound(soundSet);
        if (stepSound != null) {
            lines.addAll(renderSoundList("Step Sounds[P]", engine.getIsolator().primitives().getAssociations(stepSound)));
        }
        lines.add("");
        return lines;
    }

    private List<String> entityLines(EntityHitResult hit) {
        var entity = hit.getEntity();
        List<String> lines = new ArrayList<>();
        lines.add(String.format("Targeted Entity Step Mode: %s", engine.getIsolator().locomotions().lookup(entity)));
        lines.addAll(renderSoundList("Step Sounds[G]", engine.getIsolator().golems().getAssociations(entity.getType())));
        return lines;
    }

    private List<String> renderSoundList(String title, Map<String, SoundsKey> sounds) {
        if (sounds.isEmpty()) {
            return List.of();
        }
        List<String> list = new ArrayList<>();
        StringBuilder combinedList = new StringBuilder(ChatFormatting.UNDERLINE + title + ChatFormatting.RESET + ": [ ");
        boolean first = true;
        for (var entry : sounds.entrySet()) {
            if (!first) {
                combinedList.append(" / ");
            }
            first = false;

            if (!entry.getKey().isEmpty()) {
                combinedList.append(entry.getKey()).append(":");
            }
            combinedList.append(entry.getValue().raw());
        }
        combinedList.append(" ]");
        list.add(combinedList.toString());

        if (!list.isEmpty()) {
            return list;
        }

        if (sounds.isEmpty()) {
            list.add(SoundsKey.UNASSIGNED.raw());
        } else {
            sounds.forEach((key, value) -> {
                list.add((key.isEmpty() ? "default" : key) + ": " + value.raw());
            });
        }

        return list;
    }
}
