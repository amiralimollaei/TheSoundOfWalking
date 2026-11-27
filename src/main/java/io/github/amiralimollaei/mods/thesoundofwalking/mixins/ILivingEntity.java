package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public interface ILivingEntity {
    @Accessor("jumping")
    boolean isJumping();
}
