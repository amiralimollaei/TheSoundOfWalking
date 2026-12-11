package io.github.amiralimollaei.mods.thesoundofwalking.hud;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public record FactGroup(Identifier id, Component title, LegacyColumn legacyColumn) {
    public enum LegacyColumn {
        GAME, SYSTEM
    }
}
