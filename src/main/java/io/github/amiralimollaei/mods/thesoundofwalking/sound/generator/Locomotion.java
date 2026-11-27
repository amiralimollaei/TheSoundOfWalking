package io.github.amiralimollaei.mods.thesoundofwalking.sound.generator;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiFunction;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public enum Locomotion {
    NONE,
    BIPED((entity, engine) -> new TerrestrialStepSoundGenerator(entity, engine, new Modifier<>())),
    QUADRUPED((entity, engine) -> new TerrestrialStepSoundGenerator(entity, engine, new QuadrupedModifier())),
    FLYING((entity, engine) -> new WingedStepSoundGenerator(entity, engine, new QuadrupedModifier())),
    FLYING_BIPED((entity, engine) -> new WingedStepSoundGenerator(entity, engine, new Modifier<>()));

    private static final Map<String, Locomotion> REGISTRY = new Object2ObjectOpenHashMap<>();

    static {
        for (Locomotion i : values()) {
            REGISTRY.put(i.name(), i);
            REGISTRY.put(String.valueOf(i.ordinal()), i);
        }
    }

    private final BiFunction<LivingEntity, SoundEngine, Optional<StepSoundGenerator>> constructor;

    private static final String AUTO_TRANSLATION_KEY = "menu.the_sound_of_walking.stance.auto";
    private final String translationKey = "menu.the_sound_of_walking.stance." + name().toLowerCase(Locale.ROOT);

    Locomotion() {
        //~ if >1.21.1 'entity, engine' -> '_, _'
        constructor = (entity, engine) -> Optional.empty();
    }

    Locomotion(BiFunction<LivingEntity, SoundEngine, StepSoundGenerator> gen) {
        constructor = (entity, engine) -> Optional.of(gen.apply(entity, engine));
    }

    public Optional<StepSoundGenerator> supplyGenerator(LivingEntity entity, SoundEngine engine) {
        return constructor.apply(entity, engine);
    }

    public Component getOptionName() {
        return Component.translatable(this == NONE ? AUTO_TRANSLATION_KEY : translationKey);
    }

    public Component getOptionTooltip() {
        return Component.translatable(translationKey + ".tooltip");
    }

    public static Locomotion byName(String name) {
        return REGISTRY.getOrDefault(name, BIPED);
    }

    public static Locomotion forLiving(Entity entity, Locomotion fallback) {
        return fallback;
    }

    public static Locomotion forPlayer(Player ply, Locomotion preference) {
        if (preference == NONE) {
            return Locomotion.BIPED;
        }

        return preference;
    }
}
