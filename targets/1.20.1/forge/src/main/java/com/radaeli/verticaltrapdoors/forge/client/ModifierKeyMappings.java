package com.radaeli.verticaltrapdoors.forge.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.radaeli.verticaltrapdoors.client.ModifierToggleConstants;
import com.radaeli.verticaltrapdoors.forge.VerticalTrapdoorsForge;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Registers the remappable modifier toggle keybind on Forge 1.20.1. */
@Mod.EventBusSubscriber(modid = VerticalTrapdoorsForge.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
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
