package io.github.amiralimollaei.mods.thesoundofwalking.config;

//? if 1.21.1 {
/*import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
*///?}
import net.minecraft.network.chat.Component;

public enum DebugHudVisibility {
    OFF("options.off"),
    //? if 1.21.1 {
    /*IN_OVERLAY("menu." + TheSoundOfWalking.MOD_ID + ".debug_hud.in_overlay"),
    ALWAYS("menu." + TheSoundOfWalking.MOD_ID + ".debug_hud.always");
    *///?} else {
    IN_OVERLAY("debug.entry.overlay"),
    ALWAYS("debug.entry.always");
    //?}

    private final String translationKey;

    DebugHudVisibility(String translationKey) {
        this.translationKey = translationKey;
    }

    public Component label() {
        return Component.translatable(translationKey);
    }
}
