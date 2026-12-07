package com.radaeli.verticaltrapdoors.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.neoforge.VerticalTrapdoors;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/** Registers the remappable modifier toggle keybind on NeoForge 1.21.1. */
@EventBusSubscriber(modid = VerticalTrapdoors.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class ModifierKeyMappings {
    public static final KeyMapping TOGGLE_MODIFIERS = new KeyMapping(
            ModifierToggleConstants.TOGGLE_KEY,
            InputConstants.UNKNOWN.getValue(),
            ModifierToggleConstants.CATEGORY_KEY);

    private ModifierKeyMappings() {}

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(TOGGLE_MODIFIERS);
    }
}
