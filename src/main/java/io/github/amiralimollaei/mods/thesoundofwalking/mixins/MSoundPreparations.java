package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.client.sounds.SoundManager$Preparations")
abstract class MSoundPreparations {
    @ModifyExpressionValue(
            method = "handleRegistration",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/resources/sounds/SoundEventRegistration;getSubtitle()Ljava/lang/String;"
            )
    )
    private String adaptLegacySubtitle(String subtitle, Identifier event) {
        return LegacySoundPack.adaptSubtitle(event, subtitle);
    }
}
