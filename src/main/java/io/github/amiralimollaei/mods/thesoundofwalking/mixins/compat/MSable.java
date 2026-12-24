package io.github.amiralimollaei.mods.thesoundofwalking.mixins.compat;

//? if 1.21.1 {
/*import dev.ryanhcode.sable.Sable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.amiralimollaei.mods.thesoundofwalking.world.BlockSoundSolver;
import io.github.amiralimollaei.mods.thesoundofwalking.world.compat.sable.SableSubLevelExtension;

@Mixin(Sable.class)
public class MSable {
    @Inject(at=@At("HEAD"), method = "<clinit>")
    private static void theSoundOfWalking$registerSableCompat(CallbackInfo ci) {
        BlockSoundSolver.registerSubLevelExtension(new SableSubLevelExtension());
    }
}
*///?}