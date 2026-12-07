package com.radaeli.verticaltrapdoors.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.fabric.network.FabricCompatibilityHandshakeClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;

public final class VerticalTrapdoorsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                ModifierToggleConstants.TOGGLE_KEY,
                InputConstants.UNKNOWN.getValue(),
                ModifierToggleConstants.CATEGORY_KEY));
        AltModifierClient.setToggleKey(toggleKey);
        FabricCompatibilityHandshakeClient.register();
        ClientTickEvents.END_CLIENT_TICK.register(AltModifierClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AltModifierClient.clear());
    }
}
