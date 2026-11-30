package io.github.amiralimollaei.mods.thesoundofwalking.sound;

import java.util.Optional;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.Locomotion;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.generator.StepSoundGenerator;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public interface StepSoundSource {
    Optional<StepSoundGenerator> theSoundOfWalking$getStepGenerator(SoundEngine engine);

    boolean theSoundOfWalking$isStepBlocked();

    final class Container implements StepSoundSource {
        private Locomotion locomotion;
        private Optional<StepSoundGenerator> stepSoundGenerator = Optional.empty();

        private final LivingEntity entity;

        public Container(LivingEntity entity) {
            this.entity = entity;
        }

        @Override
        public Optional<StepSoundGenerator> theSoundOfWalking$getStepGenerator(SoundEngine engine) {
            Locomotion loco = engine.getIsolator().locomotions().lookup(entity);

            if (stepSoundGenerator == null || loco != locomotion) {
                locomotion = loco;
                stepSoundGenerator = loco.supplyGenerator(entity, engine);
            }
            return stepSoundGenerator;
        }

        @Override
        public boolean theSoundOfWalking$isStepBlocked() {
            SoundEngine engine = TheSoundOfWalking.getInstance().getEngine();
            if (!engine.getConfig().isExclusiveMode() && !(entity instanceof Player)) {
                return false;
            }
            return engine.isEnabledFor(entity) && theSoundOfWalking$getStepGenerator(engine).isPresent();
        }
    }
}
