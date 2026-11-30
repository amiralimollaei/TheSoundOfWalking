package io.github.amiralimollaei.mods.thesoundofwalking.mixins;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import io.github.amiralimollaei.mods.thesoundofwalking.TheSoundOfWalking;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;

@Mixin(ClientPacketListener.class)
public abstract class MClientPlayNetworkHandler {

    @Inject(
        method = "handleSoundEvent(Lnet/minecraft/network/protocol/game/ClientboundSoundPacket;)V",
        at = @At(
            value = "INVOKE",
            //~ if >1.21.1 'world/entity/player/Player;' -> 'world/entity/Entity;'
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;playSeededSound(Lnet/minecraft/world/entity/Entity;DDDLnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFJ)V",
            shift = Shift.BEFORE),
        cancellable = true)
    public void onHandleSoundEffect(ClientboundSoundPacket packet, CallbackInfo info) {
        if (TheSoundOfWalking.getInstance().getEngine().onSoundReceived(packet)) {
            info.cancel();
        }
    }
}
