package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

//? if >1.21.1 {
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.WalkingDebugScreenEntry;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Hud;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//? if >=26.4-* {
/*import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.core.WritableRegistry;
*///?}

@Mixin(DebugScreenEntries.class)
abstract class MDebugScreenEntries {
    //? if >=26.4-* {
    /*@Inject(method = "bootstrap", at = @At("HEAD"))
    private static void registerWalkingEntry(WritableRegistry<DebugScreenEntry> registry, CallbackInfo info) {
        Hud.registerDebugScreenEntry(new WalkingDebugScreenEntry());
    }
    *///?} else {
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void registerWalkingEntry(CallbackInfo info) {
        Hud.registerDebugScreenEntry(new WalkingDebugScreenEntry());
    }
    //?}
}
//?}
