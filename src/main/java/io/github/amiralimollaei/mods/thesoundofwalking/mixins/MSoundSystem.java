package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import io.github.amiralimollaei.mods.thesoundofwalking.sound.player.ImmediateSoundPlayer;
import net.minecraft.client.Options;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
//? if <26.4-* {
import net.minecraft.util.Mth;
//?}

@Mixin(SoundEngine.class)
abstract class MSoundSystem {
    @Shadow
    private @Final Options options;

    @ModifyReturnValue(method = "calculateVolume(Lnet/minecraft/client/resources/sounds/SoundInstance;)F", at = @At("RETURN"))
    private float adjustSoundVolume(float volume, SoundInstance sound) {
        if (sound instanceof ImmediateSoundPlayer.UncappedSoundInstance t) {
            //? if >=26.4-* {
            /*return Math.clamp(sound.getVolume() * options.getFinalSoundSourceVolume(sound.getSource()), 0, t.getMaxVolume());*/
            //?} else {
            //~ if >1.21.1 getSoundSourceVolume -> getFinalSoundSourceVolume
            return Mth.clamp(sound.getVolume() * options.getFinalSoundSourceVolume(sound.getSource()), 0, t.getMaxVolume());
            //?}
        }
        return volume;
    }
}
