package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WeighedSoundEvents.class)
abstract class MWeighedSoundEvents
        //? if >=26.4-*
        /*implements LegacySoundPack.SubtitleFallback*/
{
    @Unique
    private Component walking$subtitleFallback;

    //? if <26.4-* {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void setSubtitleFallback(Identifier event, String subtitle, CallbackInfo ci) {
        String key = LegacySoundPack.subtitleFallbackKey(event, subtitle);
        if (key != null) {
            walking$subtitleFallback = Component.translatable(key);
        }
    }
    //?} else {
    /*@Override
    public void walking$setSubtitleFallback(Identifier event, Component subtitle) {
        if (subtitle != null && subtitle.getContents() instanceof TranslatableContents original) {
            String key = LegacySoundPack.subtitleFallbackKey(event, original.getKey());
            if (key != null) {
                walking$subtitleFallback = Component.translatable(key);
            }
        }
    }*/
    //?}

    @ModifyReturnValue(method = "getSubtitle", at = @At("RETURN"))
    private Component selectSubtitle(Component subtitle) {
        Component fallback = walking$subtitleFallback;
        if (fallback != null && subtitle != null && subtitle.getContents() instanceof TranslatableContents original) {
            Language language = Language.getInstance();
            if (!language.has(original.getKey())
                    && language.has(((TranslatableContents) fallback.getContents()).getKey())) {
                return fallback;
            }
        }
        return subtitle;
    }
}
