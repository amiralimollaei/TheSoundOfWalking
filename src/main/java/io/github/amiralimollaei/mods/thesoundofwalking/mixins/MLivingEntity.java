package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.StepSoundSource;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.StepSoundGenerator;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntity.class)
abstract class MLivingEntity extends Entity implements StepSoundSource {
    MLivingEntity() {super(null, null);}
    @Unique
    private final StepSoundSource stepSoundSource = new StepSoundSource.Container((LivingEntity)(Object)this);
    @Override
    public Optional<StepSoundGenerator> theSoundOfWalking$getStepGenerator(SoundEngine engine) {
        return stepSoundSource.theSoundOfWalking$getStepGenerator(engine);
    }
    @Override
    public boolean theSoundOfWalking$isStepBlocked() {
        return stepSoundSource.theSoundOfWalking$isStepBlocked();
    }
}
