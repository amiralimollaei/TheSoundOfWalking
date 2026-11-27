package io.github.amiralimollaei.mods.thesoundofwalking.sound.generator;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.State;
import net.minecraft.world.entity.LivingEntity;

public class Modifier<T extends StepSoundGenerator> {
    protected void stepped(T generator, LivingEntity ply, State event) {

    }

    protected float reevaluateDistance(State event, float distance) {
        return distance;
    }
}
