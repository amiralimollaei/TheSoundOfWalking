package io.github.amiralimollaei.mods.thesoundofwalking.sound.generator;

import java.util.Random;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.State;
import net.minecraft.world.entity.LivingEntity;

public class QuadrupedModifier extends Modifier<TerrestrialStepSoundGenerator> {
    //private static final int STEPPING_FUNCTION = 2;

    private static final float OVERALL_MULTIPLIER = 1.85f / 2;
    private static final float NDM = 0.2f;

    private int hoof = 0;

    private float nextWalkDistanceMultiplier = 0.05f;

    private final Random rand = new Random();

    @Override
    protected void stepped(TerrestrialStepSoundGenerator generator, LivingEntity ply, State event) {
        if (hoof == 0 || hoof == 2) {
            nextWalkDistanceMultiplier = rand.nextFloat();
        }

        hoof = (hoof + 1) % 3;

        if (event == State.WALK) {
            generator.produceStep(event);
        }
    }

    @Override
    protected float reevaluateDistance(State event, float distance) {
        switch (event) {
            case WALK -> {
                double pond = Math.pow(nextWalkDistanceMultiplier, 2) * NDM;
                if (hoof == 1 || hoof == 3) {
                    return (float) (distance * pond * OVERALL_MULTIPLIER);
                }
                return (float) (distance * (1 - pond) * OVERALL_MULTIPLIER);
            }
            case RUN -> {
                if (hoof == 0) {
                    return distance * 0.8f;
                } else {
                    return distance * 0.3f;
                }
            }
            default -> {
                return distance;
            }
        }
    }
}
