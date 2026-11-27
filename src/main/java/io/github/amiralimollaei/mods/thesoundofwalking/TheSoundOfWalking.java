package io.github.amiralimollaei.mods.thesoundofwalking;

import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
//? if <=26.2 {
 import org.lwjgl.glfw.GLFW;
//?}

import com.mojang.blaze3d.platform.InputConstants;

import io.github.amiralimollaei.mods.thesoundofwalking.platform.PlatformService;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Edge;

public class TheSoundOfWalking {
    public static final Logger logger = LogManager.getLogger(ModMetadata.ID);

    //? if >1.21.1 {
    private static final KeyMapping.Category KEY_BINDING_CATEGORY = PlatformService.INSTANCE.createKeyMappingCategory(id("category"));
    //?} else {
    /*private static final String KEY_BINDING_CATEGORY = "key.category.the_sound_of_walking.category";*/
    //?}

    public static final String MOD_ID = ModMetadata.ID;
    public static final Component MOD_NAME = Component.literal(ModMetadata.NAME);

    public static Identifier id(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

    private static TheSoundOfWalking instance;

    public static TheSoundOfWalking getInstance() {
        return instance;
    }

    private final Path configDir = PlatformService.INSTANCE.getConfigDir().resolve(MOD_ID);
    private final WalkingConfig config = new WalkingConfig(configDir.resolve("userconfig.json"));
    private final SoundEngine engine = new SoundEngine(config);
    private final WalkingDebugHud debugHud = new WalkingDebugHud(engine);
    //~ if >26.2 'InputConstants.Type.KEYSYM' -> 'InputConstants.Type.KEYBOARD'
    private final KeyMapping optionsKeyBinding = new KeyMapping("key.the_sound_of_walking.settings", InputConstants.Type.KEYSYM, InputConstants.KEY_F10, KEY_BINDING_CATEGORY);
    //~ if >26.2 'InputConstants.Type.KEYSYM' -> 'InputConstants.Type.KEYBOARD'
    private final KeyMapping toggleKeyBinding = new KeyMapping("key.the_sound_of_walking.toggle", InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), KEY_BINDING_CATEGORY);
    private final Edge toggler = new Edge(z -> {
        if (z) {
            config.setDisabled(!config.getDisabled());
            saveAndReloadConfig();
        }
    });

    private final AtomicBoolean configChanged = new AtomicBoolean();
    private boolean prevEnabled = config.getEnabled();


    private TheSoundOfWalking() {
    }

    public WalkingDebugHud getDebugHud() {
        return debugHud;
    }

    public SoundEngine getEngine() {
        return engine;
    }

    public WalkingConfig getConfig() {
        return config;
    }

    public KeyMapping getOptionsKeyBinding() {
        return optionsKeyBinding;
    }

    public static void initializeClient() {
        if (instance != null) {return;}
        instance = new TheSoundOfWalking();
        instance.config.load();
        PlatformService.INSTANCE.registerClientHooks(
                instance::onTick,
                instance.engine,
                instance.debugHud,
                instance.optionsKeyBinding,
                instance.toggleKeyBinding
        );
    }

    private void onTick(Minecraft client) {
        Optional.ofNullable(client.player).filter(e -> !e.isRemoved()).ifPresent(cameraEntity -> {
            //? if >=26.2 {
            if (client.gui.screen() == null) {
            //?} else {
            /*if (client.screen == null) {*/
            //?}
                if (optionsKeyBinding.isDown()) {
                    //? if >=26.2 {
                    client.gui.setScreen(new WalkingOptionsScreen().build(client.gui.screen()));
                    //?} else {
                    /*client.setScreen(new WalkingOptionsScreen().build(client.screen));*/
                    //?}
                }
                toggler.accept(toggleKeyBinding.isDown());
            }

            engine.onFrame(client, cameraEntity);
        });
    }

    void onEnabledStateChange(boolean enabled) {
        engine.reload();
        showSystemToast(
                MOD_NAME,
                Component.translatable("key.the_sound_of_walking.toggle." + (enabled ? "enabled" : "disabled")).withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
    }

    public void showSystemToast(Component title, Component body) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        client.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));
        //?} else if >1.21.1 {
        /*client.getToastManager().addToast(SystemToast.multiline(client, SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));*/
        //?} else {
        /*client.getToasts().addToast(SystemToast.multiline(client, SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));*/
        //?}
    }

    public void saveAndReloadConfig() {
        config.save();
        boolean enabled = config.getEnabled();
        if (prevEnabled != enabled) {
            onEnabledStateChange(enabled);
            prevEnabled = enabled;
        }
        engine.reload();
    }
}
