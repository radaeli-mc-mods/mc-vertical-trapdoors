package com.radaeli.verticaltrapdoors.neoforge.client;

import com.radaeli.verticaltrapdoors.AltModifierState;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.neoforge.VerticalTrapdoors;
import com.radaeli.verticaltrapdoors.neoforge.network.AltModifierPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

/** Sends Alt key and modifier-toggle state before the matching block-use packet. */
@EventBusSubscriber(modid = VerticalTrapdoors.MOD_ID, value = Dist.CLIENT)
public final class AltInputSync {
    private static boolean modifiersEnabled = true;
    private static boolean lastSentDown;
    private static boolean lastSentEnabled = true;

    private AltInputSync() {
    }

    @SubscribeEvent
    public static void onAltKey(InputEvent.Key event) {
        if (event.getKey() == GLFW.GLFW_KEY_LEFT_ALT || event.getKey() == GLFW.GLFW_KEY_RIGHT_ALT) {
            syncState();
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        syncBeforeBlockUse();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        reset();
    }

    public static void syncBeforeBlockUse() {
        syncState(true);
    }

    public static void syncState() {
        syncState(false);
    }

    private static void syncState(boolean pollToggle) {
        Minecraft minecraft = Minecraft.getInstance();
        boolean connected = minecraft.player != null && minecraft.getConnection() != null;

        if (!connected) {
            reset();
            return;
        }

        if (pollToggle) {
            pollToggle(minecraft);
        }

        boolean focused = minecraft.getWindow().isFocused();
        boolean down = modifiersEnabled && focused && !GameplayScreen.isOpen(minecraft) && minecraft.hasAltDown();
        AltModifierState.setLocalDown(minecraft.player, down);
        AltModifierState.setLocalEnabled(minecraft.player, modifiersEnabled);

        if (down != lastSentDown || modifiersEnabled != lastSentEnabled) {
            net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(
                    new AltModifierPayload(down, modifiersEnabled));
            lastSentDown = down;
            lastSentEnabled = modifiersEnabled;
        }
    }

    private static void pollToggle(Minecraft minecraft) {
        boolean toggled = false;
        while (ModifierKeyMappings.TOGGLE_MODIFIERS.consumeClick()) {
            modifiersEnabled = !modifiersEnabled;
            toggled = true;
        }
        if (toggled) {
            minecraft.player.sendOverlayMessage(Component.translatable(
                    modifiersEnabled
                            ? ModifierToggleConstants.ENABLED_MESSAGE_KEY
                            : ModifierToggleConstants.DISABLED_MESSAGE_KEY));
            minecraft.player.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP,
                    ModifierToggleConstants.SOUND_VOLUME,
                    modifiersEnabled ? ModifierToggleConstants.ENABLED_PITCH : ModifierToggleConstants.DISABLED_PITCH);
        }
    }

    private static void reset() {
        while (ModifierKeyMappings.TOGGLE_MODIFIERS.consumeClick()) {}
        AltModifierState.clearLocalState();
        modifiersEnabled = true;
        lastSentDown = false;
        lastSentEnabled = true;
    }
}
