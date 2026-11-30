package io.github.amiralimollaei.mods.thesoundofwalking.world;

import java.io.IOException;
import java.util.Locale;
import java.util.Map;

import com.google.gson.JsonObject;

import io.github.amiralimollaei.mods.thesoundofwalking.util.JsonObjectWriter;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Multiversion;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;

public class PrimitiveLookup extends AbstractSubstrateLookup<SoundEvent> {
    public PrimitiveLookup(JsonObject json) {
        super(json);
    }

    @Override
    protected Identifier getId(SoundEvent key) {
        return Multiversion.soundId(key);
    }

    public static void writeToReport(Lookup<SoundEvent> lookup, boolean full, JsonObjectWriter writer, Map<String, SoundType> groups) throws IOException {
        writer.each(groups.values(), group -> {
            SoundEvent event = BlockSounds.stepSound(group);
            if (event != null && (full || !lookup.contains(event))) {
                writer.field(getKey(group), lookup.getAssociation(event, getSubstrate(group)).raw());
            }
        });
    }

    public static String getSubstrate(SoundType group) {
        return String.format(Locale.ENGLISH, "%.2f_%.2f", BlockSounds.volume(group), BlockSounds.pitch(group));
    }

    public static String getKey(SoundType group) {
        var step = BlockSounds.stepSound(group);
        return step == null ? "NO_SOUND" : Multiversion.soundId(step) + "@" + getSubstrate(group);
    }
}
