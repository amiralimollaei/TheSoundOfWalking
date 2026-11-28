package io.github.amiralimollaei.mods.thesoundofwalking.sound;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingConfig;
import io.github.amiralimollaei.mods.thesoundofwalking.config.Variator;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.AcousticLibrary;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.AcousticsPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.DelayedSoundPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.SoundPlayer;
import io.github.amiralimollaei.mods.thesoundofwalking.util.JsonObjectWriter;
import io.github.amiralimollaei.mods.thesoundofwalking.util.BlockReport.Reportable;
import io.github.amiralimollaei.mods.thesoundofwalking.world.BiomeVarianceLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.GolemLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.HeuristicStateLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Index;
import io.github.amiralimollaei.mods.thesoundofwalking.world.LocomotionLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.Lookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.PrimitiveLookup;
import io.github.amiralimollaei.mods.thesoundofwalking.world.StateLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
//? if >=26.2 {
import net.minecraft.world.entity.EntityTypes;
//?}
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

public record Isolator (
        Variator variator,
        Index<Entity, Locomotion> locomotions,
        HeuristicStateLookup heuristics,
        Lookup<EntityType<?>> golems,
        Lookup<BlockState> globalBlocks,
        Map<EntityType<?>, Lookup<BlockState>> blocks,
        Index<Identifier, BiomeVarianceLookup.BiomeVariance> biomes,
        Lookup<SoundEvent> primitives,
        AcousticLibrary acoustics
    ) implements Reportable {
    Isolator(WalkingConfig config, SoundPlayer soundPlayer) {
        this(new Variator(),
                new LocomotionLookup(config),
                new HeuristicStateLookup(),
                new Lookup<>(),
                new Lookup<>(),
                new HashMap<>(),
                new BiomeVarianceLookup(),
                new Lookup<>(),
                new AcousticsPlayer(new DelayedSoundPlayer(soundPlayer))
        );
    }

    public Lookup<BlockState> blocks(EntityType<?> sourceType) {
        //? if >=26.2 {
        if (sourceType == EntityTypes.PLAYER) {
        //?} else {
        /*if (sourceType == EntityType.PLAYER) {*/
        //?}
            return globalBlocks();
        }
        return blocks.getOrDefault(sourceType, globalBlocks());
    }

    @Override
    public void writeToReport(LevelReader level, boolean full, JsonObjectWriter writer, Map<String, SoundType> groups) throws IOException {
        writer.object(() -> {
            writer.object("blocks", () -> StateLookup.writeToReport(level, globalBlocks(), full, writer, groups));
            writer.object("golems", () -> GolemLookup.writeToReport(golems(), full, writer, groups));
            writer.object("entities", () -> locomotions().writeToReport(level, full, writer, groups));
            writer.object("primitives", () -> PrimitiveLookup.writeToReport(primitives(), full, writer, groups));
        });
    }
}
