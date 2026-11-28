package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import java.util.Map;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

//? if >=26.4-* {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.injection.At;*/
//?}

@Mixin(targets = "net.minecraft.client.sounds.SoundManager$Preparations")
public interface MSoundPreparations {
    @Accessor("soundCache")
    Map<Identifier, Resource> walking$getSoundCache();
}

//? if >=26.4-* {
/*@Mixin(targets = "net.minecraft.client.sounds.SoundManager$Preparations")
abstract class MSoundPreparationSubtitles {
    @WrapOperation(
            method = "handleRegistration",
            at = @At(value = "NEW", target = "(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/client/sounds/WeighedSoundEvents;"),
            require = 1
    )
    private WeighedSoundEvents attachSubtitleFallback(Component subtitle, Operation<WeighedSoundEvents> create,
            @Local(argsOnly = true) Identifier event) {
        var sounds = create.call(subtitle);
        ((LegacySoundPack.SubtitleFallback) (Object) sounds).walking$setSubtitleFallback(event, subtitle);
        return sounds;
    }
}*/
//?}
