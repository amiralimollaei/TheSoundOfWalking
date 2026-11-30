package io.github.amiralimollaei.mods.thesoundofwalking.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
//? if >1.21.1 {
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.equipment.Equippable;
//?} else {
/*import net.minecraft.world.item.Equipable;*/
//?}
import org.jetbrains.annotations.Nullable;

public final class Multiversion {
    private Multiversion() {}

    public static Screen screen() {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        return client.gui.screen();
        //?} else {
        /*return client.screen;
        *///?}
    }

    public static void setScreen(Screen screen) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        client.gui.setScreen(screen);
        //?} else {
        /*client.setScreen(screen);
        *///?}
    }

    public static void showSystemToast(Component title, Component body) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        client.gui.toastManager().addToast(new SystemToast(SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));
        //?} elif >1.21.1 {
        /*client.getToastManager().addToast(SystemToast.multiline(client, SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));
        *///?} else {
        /*client.getToasts().addToast(SystemToast.multiline(client, SystemToast.SystemToastId.PACK_LOAD_FAILURE, title, body));
        *///?}
    }

    public static void addSystemChatMessage(Component message) {
        Minecraft client = Minecraft.getInstance();
        //? if >=26.2 {
        ChatComponent chat = client.gui.hud.getChat();
        //?} else {
        /*ChatComponent chat = client.gui.getChat();*/
        //?}
        //~ if >=26.1 addMessage -> addClientSystemMessage
        chat.addClientSystemMessage(message);
    }

    public static Identifier soundId(SoundEvent sound) {
        //~ if >1.21.1 getLocation -> location
        return sound.location();
    }

    public static Identifier keyId(ResourceKey<?> key) {
        //~ if >1.21.1 location -> identifier
        return key.identifier();
    }

    @Nullable
    public static SoundEvent equipSound(ItemStack stack) {
        //? if >1.21.1 {
        return equipSound(stack.get(DataComponents.EQUIPPABLE), null);
        //?} else {
        /*return equipSound(Equipable.get(stack), null);*/
        //?}
    }

    @Nullable
    public static SoundEvent footwearSound(Item item) {
        //? if >1.21.1 {
        return equipSound(item.components().get(DataComponents.EQUIPPABLE), EquipmentSlot.FEET);
        //?} else {
        /*return equipSound(Equipable.get(item.getDefaultInstance()), EquipmentSlot.FEET);*/
        //?}
    }

    @Nullable
    //~ if >1.21.1 Equipable -> Equippable
    private static SoundEvent equipSound(@Nullable Equippable equipment, @Nullable EquipmentSlot requiredSlot) {
        //~ if >1.21.1 getEquipmentSlot -> slot
        if (equipment == null || (requiredSlot != null && equipment.slot() != requiredSlot)) {
            return null;
        }
        //? if >=26.4-* {
        /*var sound = equipment.equipSound().orElse(null);*/
        //?} else {
        //~ if >1.21.1 getEquipSound -> equipSound
        var sound = equipment.equipSound();
        //?}
        return sound == null ? null : sound.value();
    }
}
