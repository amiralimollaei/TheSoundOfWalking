package io.github.amiralimollaei.mods.thesoundofwalking.world;

import io.github.amiralimollaei.mods.thesoundofwalking.WalkingConfig;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.util.JsonObjectWriter;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
//? if >1.21.1 {
import net.minecraft.world.entity.EntitySpawnReason;
//?}
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;

import java.io.IOException;
import java.util.Map;
import java.util.function.Consumer;

public class LocomotionLookup implements Index<Entity, Locomotion> {
    private final Map<Identifier, Locomotion> values = new Object2ObjectLinkedOpenHashMap<>();

    private final WalkingConfig config;

    public LocomotionLookup(WalkingConfig config) {
        this.config = config;
    }

    @Override
    public Locomotion lookup(Entity key) {
        if (key instanceof Player player) {
            return Locomotion.forPlayer(player, config.getLocomotion());
        }
        return Locomotion.forLiving(key, values.getOrDefault(EntityType.getKey(key.getType()), Locomotion.BIPED));
    }

    @Override
    public Loader createLoader() {
        return (key, value) -> values.put(Identifier.parse(key), Locomotion.byName(value.getAsString().toUpperCase()));
    }

    public void forEachUnknownType(Consumer<Identifier> consumer) {
        for (Identifier id : values.keySet()) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                consumer.accept(id);
            }
        }
    }

    @Override
    public boolean contains(Identifier key) {
        return values.containsKey(key);
    }

    @Override
    public void writeToReport(LevelReader level, boolean full, JsonObjectWriter writer, Map<String, SoundType> groups) throws IOException {
        writer.each(BuiltInRegistries.ENTITY_TYPE, type -> {
            Identifier id = EntityType.getKey(type);
            if (full || !contains(id)) {
                //~ if >1.21.1 'create(Minecraft.getInstance().level)' -> 'create(Minecraft.getInstance().level, EntitySpawnReason.CHUNK_GENERATION)'
                if (type.create(Minecraft.getInstance().level, EntitySpawnReason.CHUNK_GENERATION) instanceof LivingEntity) {
                    writer.field(id.toString(), values.getOrDefault(id, Locomotion.NONE).name());
                }
            }
        });
    }
}
