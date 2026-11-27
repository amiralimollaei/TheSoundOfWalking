package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.StepSoundSource;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.StepSoundGenerator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
abstract class MLivingEntity extends Entity implements StepSoundSource {
    MLivingEntity() {super(null, null);}
    private final StepSoundSource stepSoundSource = new StepSoundSource.Container((LivingEntity)(Object)this);
    @Override
    public Optional<StepSoundGenerator> getStepGenerator(SoundEngine engine) {
        return stepSoundSource.getStepGenerator(engine);
    }
    @Override
    public boolean isStepBlocked() {
        return stepSoundSource.isStepBlocked();
    }
}
