package io.github.amiralimollaei.mods.thesoundofwalking;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.serialization.JsonOps;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.acoustics.Acoustic;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.pack.LegacySoundPack;
import net.minecraft.server.packs.resources.ResourceManager;

final class AcousticExport {
    private static final Gson JSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Pattern PRESET_NAME = Pattern.compile("[a-z0-9_.-]*[a-z0-9_-](?:/[a-z0-9_.-]*[a-z0-9_-])*");

    private AcousticExport() {}

    static void write(ResourceManager resources, Path directory) throws IOException {
        var presets = new LinkedHashMap<String, Acoustic>();
        try (var definitions = LegacySoundPack.presets(resources)) {
            definitions.forEachOrdered(preset -> {
                String name = preset.name().toLowerCase(Locale.ROOT);
                if (PRESET_NAME.matcher(name).matches()) {
                    presets.put(name, preset.acoustic());
                } else {
                    TheSoundOfWalking.logger.warn("Skipping acoustic with unsafe export name: {}", preset.name());
                }
            });
        }
        if (presets.isEmpty()) {
            Files.delete(directory);
            throw new IOException("No exportable acoustic presets found in enabled resource packs");
        }

        for (var preset : presets.entrySet()) {
            var json = Acoustic.CODEC.encodeStart(JsonOps.INSTANCE, preset.getValue()).getOrThrow();
            Path file = directory.resolve(preset.getKey() + ".json");
            Files.createDirectories(file.getParent());
            try (var writer = Files.newBufferedWriter(file, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                JSON.toJson(json, writer);
            }
        }
    }
}
