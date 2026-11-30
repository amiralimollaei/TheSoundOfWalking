package io.github.amiralimollaei.mods.thesoundofwalking.config;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.InstanceCreator;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;

/**
 * Very simple file loaded from and to JSON.
 *
 * @author Sollace
 */
public abstract class JsonFile {
    private transient final Gson gson = new GsonBuilder()
            //~ if >=26.1 'ignored' -> '_'
            .registerTypeAdapter(getClass(), (InstanceCreator<JsonFile>)_ -> this)
            .setPrettyPrinting()
            .create();

    private transient Path file;

    JsonFile() {}

    public JsonFile(Path file) {
        this.file = file;
    }

    public final void load() {
        if (Files.isReadable(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                //~ if >=26.1 'ignored' -> '_'
                var _ = load(reader);
            } catch (Exception e) {
                TheSoundOfWalking.logger.error("Invalid config", e);
            }
        }

        save();
    }

    public final JsonFile load(Reader reader) {
        return readJson(gson, reader);
    }

    protected JsonFile readJson(Gson gson, Reader reader) {
        return gson.fromJson(reader, getClass());
    }

    public final void save() {
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(file)) {
                gson.toJson(this, writer);
            }
        } catch (IOException e) {
            TheSoundOfWalking.logger.error(e);
        }
    }
}
