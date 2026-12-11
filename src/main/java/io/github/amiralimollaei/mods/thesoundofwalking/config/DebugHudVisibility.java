package io.github.amiralimollaei.mods.thesoundofwalking.config;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import net.minecraft.network.chat.Component;

public enum DebugHudVisibility {
    OFF("off"),
    IN_OVERLAY("in_overlay"),
    ALWAYS("always");

    private final String translationKey;

    DebugHudVisibility(String option) {
        this.translationKey = "menu."+ TheSoundOfWalking.MOD_ID +".debug_hud." + option;
    }

    public Component label() {
        return Component.translatable(translationKey);
    }
}
