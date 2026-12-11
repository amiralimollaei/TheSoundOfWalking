package io.github.amiralimollaei.mods.thesoundofwalking.util;

//? if 1.21.1 {
/*import java.util.ArrayList;
import java.util.List;
*///?}

import io.github.amiralimollaei.mods.thesoundofwalking.config.DebugHudVisibility;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.IDebugScreenEntry;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.DebugFactCollector;
//? if 1.21.1 {
/*import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
*///?} else {
import io.github.amiralimollaei.mods.thesoundofwalking.ModMetadata;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.WalkingDebugScreenEntry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.debug.DebugScreenEntry;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.resources.Identifier;
//? if >=26.4-* {
/*import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
*///?} else {
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
//?}
//?}

public final class Hud {
    //? if 1.21.1 {
    /*public static final DebugHudVisibility DEFAULT_DEBUG_HUD_VISIBILITY = DebugHudVisibility.IN_OVERLAY;
    private static final List<IDebugScreenEntry> LEGACY_DEBUG_ENTRIES = new ArrayList<>();
    *///?} else {
    public static final DebugHudVisibility DEFAULT_DEBUG_HUD_VISIBILITY = DebugHudVisibility.OFF;
    private static final Identifier WALKING_DEBUG_ID = Identifier.fromNamespaceAndPath(ModMetadata.ID, WalkingDebugScreenEntry.KEY);
    //? if >=26.4-* {
    /*private static final ResourceKey<DebugScreenEntry> WALKING_DEBUG_KEY = ResourceKey.create(ClientRegistries.DEBUG_SCREEN_ENTRY, WALKING_DEBUG_ID);
    *///?}
    //?}

    private Hud() {}

    public static DebugHudVisibility debugHudVisibility() {
        //? if 1.21.1 {
        /*return TheSoundOfWalking.getInstance().getConfig().getDebugHudVisibility();
        *///?} else {
        //~ if >=26.4-* WALKING_DEBUG_ID -> WALKING_DEBUG_KEY
        return switch (Minecraft.getInstance().debugEntries.getStatus(WALKING_DEBUG_ID)) {
            case NEVER -> DebugHudVisibility.OFF;
            case IN_OVERLAY -> DebugHudVisibility.IN_OVERLAY;
            case ALWAYS_ON -> DebugHudVisibility.ALWAYS;
        };
        //?}
    }

    public static void setDebugHudVisibility(DebugHudVisibility visibility) {
        //? if 1.21.1 {
        /*TheSoundOfWalking.getInstance().getConfig().setDebugHudVisibility(visibility);
        *///?} else {
        var entries = Minecraft.getInstance().debugEntries;
        var status = switch (visibility) {
            case OFF -> DebugScreenEntryStatus.NEVER;
            case IN_OVERLAY -> DebugScreenEntryStatus.IN_OVERLAY;
            case ALWAYS -> DebugScreenEntryStatus.ALWAYS_ON;
        };
        //~ if >=26.4-* WALKING_DEBUG_ID -> WALKING_DEBUG_KEY
        var key = WALKING_DEBUG_ID;
        if (entries.getStatus(key) != status) {
            entries.setStatus(key, status);
        }
        //?}
    }

    public static void registerDebugScreenEntry(IDebugScreenEntry entry) {
        //? if 1.21.1 {
        /*LEGACY_DEBUG_ENTRIES.add(entry);
        *///?} else {
        var id = Identifier.fromNamespaceAndPath(ModMetadata.ID, entry.getKey());
        DebugScreenEntry nativeEntry = (displayer, level, clientChunk, serverChunk) ->
                entry.collect(new DebugFactCollector(displayer));
        //? if >=26.4-* {
        /*Registry.register(BuiltInClientRegistries.DEBUG_SCREEN_ENTRY, id, nativeEntry);
        *///?} else {
        DebugScreenEntries.register(id, nativeEntry);
        //?}
        //?}
    }

    //? if 1.21.1 {
    /*public static void collectLegacyDebugScreenEntries(DebugFactCollector collector) {
        for (IDebugScreenEntry entry : LEGACY_DEBUG_ENTRIES) {
            entry.collect(collector);
        }
    }
    *///?}
}
