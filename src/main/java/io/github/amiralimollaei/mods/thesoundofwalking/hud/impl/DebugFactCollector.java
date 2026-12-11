package io.github.amiralimollaei.mods.thesoundofwalking.hud.impl;

//? if 1.21.1 {
/*import java.util.List;
*///?} else if >=26.4-* {
/*import java.util.Map;
import java.util.WeakHashMap;
*///?} else {
import java.util.HashSet;
import java.util.Set;
//?}

import io.github.amiralimollaei.mods.thesoundofwalking.hud.FactGroup;
import io.github.amiralimollaei.mods.thesoundofwalking.hud.IDebugFactCollector;
//? if >1.21.1 {
import net.minecraft.client.gui.components.debug.DebugScreenDisplayer;
//?}
//? if >=26.4-* {
/*import net.minecraft.client.gui.components.debug.DebugGroup;
*///?} else {
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
//?}

public final class DebugFactCollector implements IDebugFactCollector {
    //? if 1.21.1 {
    /*private final List<String> gameLines;
    private final List<String> systemLines;
    private Identifier previousGameGroup;
    private Identifier previousSystemGroup;

    public DebugFactCollector(List<String> gameLines, List<String> systemLines) {
        this.gameLines = gameLines;
        this.systemLines = systemLines;
    }
    *///?} else {
    //? if >=26.4-* {
    /*// The overlay remembers each group's column by identity between frames.
    private static final Map<FactGroup, DebugGroup> NATIVE_GROUPS = new WeakHashMap<>();
    *///?} else {
    private final Set<Identifier> titledGroups = new HashSet<>();
    //?}
    private final DebugScreenDisplayer displayer;

    public DebugFactCollector(DebugScreenDisplayer displayer) {
        this.displayer = displayer;
    }
    //?}

    @Override
    public void addFactToGroup(FactGroup group, String name, String fact) {
        //? if >=26.4-* {
        /*var nativeGroup = NATIVE_GROUPS.computeIfAbsent(group, key -> DebugGroup.Builder.titled(key.title()).build());
        displayer.addFactToGroup(nativeGroup, name, value -> value.value(fact));
        *///?} else {
        //? if 1.21.1 {
        /*boolean system = group.legacyColumn() == FactGroup.LegacyColumn.SYSTEM;
        List<String> lines = system ? systemLines : gameLines;
        var id = group.id();
        if (!id.equals(system ? previousSystemGroup : previousGameGroup)) {
            if (system) {
                previousSystemGroup = id;
            } else {
                previousGameGroup = id;
            }
            if (!lines.isEmpty()) {
                lines.add("");
            }
            String title = group.title().getString();
            if (!title.isEmpty()) {
                lines.add(ChatFormatting.UNDERLINE + title);
            }
        }
        lines.add(name + ": " + fact);
        *///?} else {
        var id = group.id();
        if (titledGroups.add(id)) {
            String title = group.title().getString();
            if (!title.isEmpty()) {
                displayer.addToGroup(id, ChatFormatting.UNDERLINE + title);
            }
        }
        displayer.addToGroup(id, name + ": " + fact);
        //?}
        //?}
    }
}
