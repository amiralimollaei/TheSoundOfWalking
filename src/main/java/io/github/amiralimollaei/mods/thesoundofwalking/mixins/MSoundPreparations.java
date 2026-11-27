package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import java.util.Map;

import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(targets = "net.minecraft.client.sounds.SoundManager$Preparations")
public interface MSoundPreparations {
    @Accessor("soundCache")
    Map<Identifier, Resource> walking$getSoundCache();
}
