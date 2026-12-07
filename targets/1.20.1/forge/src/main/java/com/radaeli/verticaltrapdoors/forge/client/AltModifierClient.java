package com.radaeli.verticaltrapdoors.forge.client;

import com.radaeli.verticaltrapdoors.AltModifierState;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.forge.VerticalTrapdoorsForge;
import com.radaeli.verticaltrapdoors.forge.network.AltModifierMessage;
import com.radaeli.verticaltrapdoors.forge.network.ForgeAltNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** Keeps local prediction and the server's per-player modifier state in sync. */
@Mod.EventBusSubscriber(modid = VerticalTrapdoorsForge.MOD_ID, value = Dist.CLIENT)
public final class AltModifierClient {
    private static boolean modifiersEnabled = true;
    private static boolean lastSentDown;
    private static boolean lastSentEnabled = true;

    private AltModifierClient() {}

    @SubscribeEvent
    public static void onAltKey(InputEvent.Key event) {
        if (event.getKey() == GLFW.GLFW_KEY_LEFT_ALT || event.getKey() == GLFW.GLFW_KEY_RIGHT_ALT) {
            syncState();
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) syncBeforeBlockUse();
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

        long window = minecraft.getWindow().getWindow();
        boolean focused = GLFW.glfwGetWindowAttrib(window, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
        boolean down = modifiersEnabled && focused && minecraft.screen == null
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS);
        AltModifierState.setLocalDown(minecraft.player, down);
        AltModifierState.setLocalEnabled(minecraft.player, modifiersEnabled);

        if (down != lastSentDown || modifiersEnabled != lastSentEnabled) {
            ForgeAltNetworking.CHANNEL.send(
                    PacketDistributor.SERVER.noArg(),
                    new AltModifierMessage(down, modifiersEnabled));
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

    private static void reset() {
        while (ModifierKeyMappings.TOGGLE_MODIFIERS.consumeClick()) {}
        AltModifierState.clearLocalState();
        modifiersEnabled = true;
        lastSentDown = false;
        lastSentEnabled = true;
    }
}
