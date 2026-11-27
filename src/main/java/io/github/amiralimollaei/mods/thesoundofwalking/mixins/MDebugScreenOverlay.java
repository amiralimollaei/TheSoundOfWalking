package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

//? if 1.21.1 {
/*import java.util.List;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
abstract class MDebugScreenOverlay {
    @Inject(method = "getGameInformation", at = @At("RETURN"))
    private void appendStatus(CallbackInfoReturnable<List<String>> info) {
        info.getReturnValue().addAll(TheSoundOfWalking.getInstance().getDebugHud().statusLines(Minecraft.getInstance()));
    }

    @Inject(method = "getSystemInformation", at = @At("RETURN"))
    private void appendTarget(CallbackInfoReturnable<List<String>> info) {
        TheSoundOfWalking.getInstance().getDebugHud().appendTargetLines(Minecraft.getInstance(), info.getReturnValue());
    }
}*/
//?}
