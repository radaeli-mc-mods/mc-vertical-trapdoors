package com.radaeli.verticaltrapdoors.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.fabric.network.FabricCompatibilityHandshakeClient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public final class VerticalTrapdoorsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("verticaltrapdoors", ModifierToggleConstants.CATEGORY_PATH));
        KeyMapping toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                ModifierToggleConstants.TOGGLE_KEY,
                InputConstants.UNKNOWN.getValue(),
                category));
        AltModifierClient.setToggleKey(toggleKey);
        FabricCompatibilityHandshakeClient.register();
        ClientTickEvents.END_CLIENT_TICK.register(AltModifierClient::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> AltModifierClient.clear());
    }
}
