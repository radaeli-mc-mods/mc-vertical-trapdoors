package com.radaeli.verticaltrapdoors.fabric.client;

import com.radaeli.verticaltrapdoors.AltModifierState;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.fabric.network.FabricAltNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

/** Predicts Alt and modifier-toggle locally and synchronizes only changes with the connected server. */
public final class AltModifierClient {
    private static KeyMapping toggleKey;
    private static boolean modifiersEnabled = true;
    private static boolean lastSentDown;
    private static boolean lastSentEnabled = true;

    private AltModifierClient() {}

    public static void setToggleKey(KeyMapping keyMapping) {
        toggleKey = keyMapping;
    }

    public static void tick(Minecraft minecraft) {
        syncBeforeBlockUse(minecraft);
    }

    public static void syncBeforeBlockUse(Minecraft minecraft) {
        syncState(minecraft, true);
    }

    public static void syncState(Minecraft minecraft) {
        syncState(minecraft, false);
    }

    private static void syncState(Minecraft minecraft, boolean pollToggle) {
        if (minecraft.player == null || minecraft.getConnection() == null
                || !ClientPlayNetworking.canSend(FabricAltNetworking.ALT_MODIFIER_ID)) {
            clear();
            return;
        }

        if (pollToggle) {
            pollToggle(minecraft);
        }

        long window = minecraft.getWindow().getWindow();
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean down = modifiersEnabled && focused && minecraft.screen == null
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS);
        AltModifierState.setLocalDown(minecraft.player, down);
        AltModifierState.setLocalEnabled(minecraft.player, modifiersEnabled);

        if (down != lastSentDown || modifiersEnabled != lastSentEnabled) {
            FriendlyByteBuf buffer = PacketByteBufs.create();
            buffer.writeBoolean(down);
            buffer.writeBoolean(modifiersEnabled);
            ClientPlayNetworking.send(FabricAltNetworking.ALT_MODIFIER_ID, buffer);
            lastSentDown = down;
            lastSentEnabled = modifiersEnabled;
        }
    }

    private static void pollToggle(Minecraft minecraft) {
        if (toggleKey == null) return;
        boolean toggled = false;
        while (toggleKey.consumeClick()) {
            modifiersEnabled = !modifiersEnabled;
            toggled = true;
        }
        if (toggled) {
            minecraft.player.displayClientMessage(Component.translatable(
                    modifiersEnabled
                            ? ModifierToggleConstants.ENABLED_MESSAGE_KEY
                            : ModifierToggleConstants.DISABLED_MESSAGE_KEY),
                    true);
            minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP,
                    ModifierToggleConstants.SOUND_VOLUME,
                    modifiersEnabled ? ModifierToggleConstants.ENABLED_PITCH : ModifierToggleConstants.DISABLED_PITCH);
        }
    }

    public static void clear() {
        if (toggleKey != null) {
            while (toggleKey.consumeClick()) {}
        }
        AltModifierState.clearLocalState();
        modifiersEnabled = true;
        lastSentDown = false;
        lastSentEnabled = true;
    }
}
