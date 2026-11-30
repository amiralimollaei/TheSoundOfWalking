package io.github.amiralimollaei.mods.thesoundofwalking.platform.fabric;

//? if fabric {
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import io.github.amiralimollaei.mods.thesoundofwalking.WalkingOptionsScreen;

public class ModMenuFactory implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return new WalkingOptionsScreen()::build;
    }
}
//?}
