package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

//? if 1.21.1 {
/*import io.github.amiralimollaei.mods.thesoundofwalking.config.DebugHudVisibility;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.LegacyDebugOverlay;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Hud;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class MDebugHudGui {
    @Shadow @Final private Minecraft minecraft;
    @Shadow @Final private DebugScreenOverlay debugOverlay;

    @Inject(method = "render", at = @At("TAIL"))
    private void renderWalkingDebugHud(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo info) {
        if (minecraft.level != null && !minecraft.options.hideGui && !debugOverlay.showDebugScreen()
                && Hud.debugHudVisibility() == DebugHudVisibility.ALWAYS) {
            ((LegacyDebugOverlay) debugOverlay).walking$renderStandalone(graphics);
        }
    }
}
*///?}
