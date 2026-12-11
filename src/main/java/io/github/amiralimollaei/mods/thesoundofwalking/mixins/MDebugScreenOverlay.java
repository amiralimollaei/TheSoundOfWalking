package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

//? if 1.21.1 {
/*import java.util.ArrayList;
import java.util.List;

import io.github.amiralimollaei.mods.thesoundofwalking.config.DebugHudVisibility;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.DebugFactCollector;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.LegacyDebugOverlay;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Hud;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(DebugScreenOverlay.class)
abstract class MDebugScreenOverlay implements LegacyDebugOverlay {
    @Unique
    private final List<String> walking$gameLines = new ArrayList<>();
    @Unique
    private final List<String> walking$systemLines = new ArrayList<>();

    @Shadow
    private void renderLines(GuiGraphics graphics, List<String> lines, boolean left) {
        throw new AssertionError();
    }

    @Inject(method = "getGameInformation", at = @At("RETURN"))
    private void appendGameFacts(CallbackInfoReturnable<List<String>> info) {
        // Vanilla builds game information before system information in the same render.
        walking$systemLines.clear();
        if (Hud.debugHudVisibility() != DebugHudVisibility.OFF) {
            Hud.collectLegacyDebugScreenEntries(new DebugFactCollector(info.getReturnValue(), walking$systemLines));
        }
    }

    @Inject(method = "getSystemInformation", at = @At("RETURN"))
    private void appendSystemFacts(CallbackInfoReturnable<List<String>> info) {
        if (!walking$systemLines.isEmpty()) {
            List<String> lines = info.getReturnValue();
            if (!lines.isEmpty()) {
                lines.add("");
            }
            for (String line : walking$systemLines) {
                lines.add(line);
            }
            walking$systemLines.clear();
        }
    }

    @Override
    public void walking$renderStandalone(GuiGraphics graphics) {
        walking$gameLines.clear();
        walking$systemLines.clear();
        Hud.collectLegacyDebugScreenEntries(new DebugFactCollector(walking$gameLines, walking$systemLines));
        graphics.drawManaged(() -> {
            renderLines(graphics, walking$gameLines, true);
            renderLines(graphics, walking$systemLines, false);
        });
    }
}
*///?}
