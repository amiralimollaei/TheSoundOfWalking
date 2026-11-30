package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;

@Mixin(SoundManager.class)
abstract class MSoundManager {
    @WrapOperation(
            method = "prepare",
            at = @At(
                    value = "INVOKE",
                    //~ if 1.21.1 Identifier -> ResourceLocation
                    target = "Lnet/minecraft/client/sounds/SoundManager$Preparations;handleRegistration(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/resources/sounds/SoundEventRegistration;)V"
            )
    )
    private void adaptSoundRegistration(@Coerce Object preparations, Identifier eventLocation,
                                        SoundEventRegistration soundEventRegistration, Operation<Void> original) {
        var soundFiles = ((MSoundPreparations) preparations).walking$getSoundCache();
        original.call(preparations, eventLocation, LegacySoundPack.adaptRegistration(eventLocation, soundEventRegistration, soundFiles));
    }
}
