package io.github.amiralimollaei.mods.thesoundofwalking.util;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.jetbrains.annotations.Nullable;
import com.google.gson.stream.JsonWriter;
import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import io.github.amiralimollaei.mods.thesoundofwalking.platform.PlatformService;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;

public interface BlockReport {
    static CompletableFuture<?> execute(Reportable reportable, String baseName, boolean full) {
        var level = Minecraft.getInstance().level;
        return execute(loc -> {
            try (var writer = JsonObjectWriter.of(new JsonWriter(Files.newBufferedWriter(loc)))) {
                reportable.writeToReport(level, full, writer, new Object2ObjectOpenHashMap<>());
            }
        }, baseName, ".json");
    }

    static CompletableFuture<?> execute(UnsafeConsumer<Path> action, String baseName, String ext) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        ChatComponent hud = client.gui.hud.getChat();
        //?} else {
        /*ChatComponent hud = client.gui.getChat();*/
        //?}
        return CompletableFuture.supplyAsync(() -> {
            try {
                Path loc = getUniqueFileName(PlatformService.INSTANCE.getConfigDir().resolve(TheSoundOfWalking.MOD_ID), baseName, ext);
                action.accept(loc);
                return loc;
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, Util.ioPool()).thenAcceptAsync(loc -> {
            //~ if >=26.1 'hud.addMessage' -> 'hud.addClientSystemMessage'
            hud.addClientSystemMessage(Component.translatable("the_sound_of_walking.report.save", Component.literal(loc.getFileName().toString()).withStyle(s -> s
                    //~ if >1.21.1 'new ClickEvent(ClickEvent.Action.OPEN_FILE, loc.toString())' -> 'new ClickEvent.OpenFile(loc.toString())'
                    .withClickEvent(new ClickEvent.OpenFile(loc.toString()))
                    .withUnderlined(true)))
                .withStyle(s -> s
                    .withColor(ChatFormatting.GREEN)));
        }, client).exceptionallyAsync(e -> {
            Throwable cause = e instanceof CompletionException && e.getCause() != null ? e.getCause() : e;
            //~ if >=26.1 'hud.addMessage' -> 'hud.addClientSystemMessage'
            hud.addClientSystemMessage(Component.translatable("the_sound_of_walking.report.error", cause.toString()).withStyle(s -> s.withColor(ChatFormatting.RED)));
            return null;
        }, client);
    }

    private static Path getUniqueFileName(Path directory, String baseName, String ext) throws IOException {
        Files.createDirectories(directory);
        for (int counter = 0; ; counter++) {
            Path loc = directory.resolve(baseName + (counter == 0 ? "" : "_" + counter) + ext);
            if (ext.isEmpty()) {
                try {
                    return Files.createDirectory(loc);
                } catch (FileAlreadyExistsException ignored) {
                    // directory exists
                }
            } else if (!Files.exists(loc)) {
                return loc;
            }
        }
    }

    interface Reportable {
        void writeToReport(@Nullable LevelReader level, boolean full, JsonObjectWriter writer, Map<String, SoundType> groups) throws IOException;
    }

    interface UnsafeConsumer<T> {
        void accept(T t) throws IOException;
    }
}
