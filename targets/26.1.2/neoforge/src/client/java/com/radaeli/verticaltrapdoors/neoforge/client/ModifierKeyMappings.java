package com.radaeli.verticaltrapdoors.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.neoforge.VerticalTrapdoors;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;

/** Registers the remappable modifier toggle keybind on NeoForge 26.1.2 and 26.2. */
@EventBusSubscriber(modid = VerticalTrapdoors.MOD_ID, value = Dist.CLIENT)
public final class ModifierKeyMappings {
    private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath(VerticalTrapdoors.MOD_ID, ModifierToggleConstants.CATEGORY_PATH));
    public static final KeyMapping TOGGLE_MODIFIERS = new KeyMapping(
            ModifierToggleConstants.TOGGLE_KEY,
            InputConstants.UNKNOWN.getValue(),
            CATEGORY);

    private ModifierKeyMappings() {}

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.registerCategory(CATEGORY);
        event.register(TOGGLE_MODIFIERS);
    }
}
