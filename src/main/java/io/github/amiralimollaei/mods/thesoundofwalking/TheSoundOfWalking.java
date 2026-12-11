package io.github.amiralimollaei.mods.thesoundofwalking;

import java.nio.file.Path;

import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mojang.blaze3d.platform.InputConstants;

//? if 1.21.1 {
/*import io.github.amiralimollaei.mods.thesoundofwalking.hud.impl.WalkingDebugScreenEntry;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Hud;
*///?}
import io.github.amiralimollaei.mods.thesoundofwalking.platform.PlatformService;
import io.github.amiralimollaei.mods.thesoundofwalking.sound.SoundEngine;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Multiversion;
import io.github.amiralimollaei.mods.thesoundofwalking.util.Edge;

public class TheSoundOfWalking {
    public static final String MOD_ID = ModMetadata.ID;
    public static final Component MOD_NAME = Component.literal(ModMetadata.NAME);

    public static final Logger logger = LogManager.getLogger(MOD_ID);

    //? if >1.21.1 {
    private static final KeyMapping.Category KEY_BINDING_CATEGORY = PlatformService.INSTANCE.createKeyMappingCategory(id("category"));
    //?} else {
    /*private static final String KEY_BINDING_CATEGORY = "key.category."+MOD_ID+".category";
    *///?}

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

    private boolean prevEnabled = config.getEnabled();

    private TheSoundOfWalking() {}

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
        //? if 1.21.1 {
        /*Hud.registerDebugScreenEntry(new WalkingDebugScreenEntry());
        *///?}
        PlatformService.INSTANCE.registerClientHooks(
                instance::onTick,
                instance.engine,
                instance.optionsKeyBinding,
                instance.toggleKeyBinding
        );
    }

    private void onTick(Minecraft client) {
        if (client.player != null && !client.player.isRemoved()) {
            if (Multiversion.screen() == null) {
                if (optionsKeyBinding.isDown()) {
                    Multiversion.setScreen(new WalkingOptionsScreen().build(null));
                }
                toggler.accept(toggleKeyBinding.isDown());
            }
        }
        engine.onFrame(client);
    }

    void onEnabledStateChange(boolean enabled) {
        engine.reload();
        Multiversion.showSystemToast(
                MOD_NAME,
                Component.translatable("key."+MOD_ID+".toggle." + (enabled ? "enabled" : "disabled"))
                        .withStyle(enabled ? ChatFormatting.GREEN : ChatFormatting.GRAY)
        );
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
