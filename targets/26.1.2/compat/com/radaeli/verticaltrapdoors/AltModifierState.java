package com.radaeli.verticaltrapdoors;

import net.minecraft.world.entity.player.Player;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tracks the predicting client's Alt and modifier-toggle state separately from each server player's state. */
public final class AltModifierState {
    private static final Set<UUID> LOCAL_DOWN = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> SERVER_DOWN = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> LOCAL_DISABLED = ConcurrentHashMap.newKeySet();
    private static final Set<UUID> SERVER_DISABLED = ConcurrentHashMap.newKeySet();

    private AltModifierState() {}

    public static void setLocalDown(Player player, boolean down) { setLocalDown(player.getUUID(), down); }
    public static void setServerDown(Player player, boolean down) { setServerDown(player.getUUID(), down); }
    public static void setLocalDown(UUID player, boolean down) { update(LOCAL_DOWN, player, down); }
    public static void setServerDown(UUID player, boolean down) { update(SERVER_DOWN, player, down); }

    public static void setLocalEnabled(Player player, boolean enabled) { setLocalEnabled(player.getUUID(), enabled); }
    public static void setServerEnabled(Player player, boolean enabled) { setServerEnabled(player.getUUID(), enabled); }
    public static void setLocalEnabled(UUID player, boolean enabled) { update(LOCAL_DISABLED, player, !enabled); }
    public static void setServerEnabled(UUID player, boolean enabled) { update(SERVER_DISABLED, player, !enabled); }

    public static boolean isDown(Player player) {
        return isDown(player.level().isClientSide(), player.getUUID());
    }

    public static boolean isDown(boolean clientSide, UUID player) {
        return (clientSide ? LOCAL_DOWN : SERVER_DOWN).contains(player);
    }

    public static boolean isEnabled(Player player) {
        return isEnabled(player.level().isClientSide(), player.getUUID());
    }

    public static boolean isEnabled(boolean clientSide, UUID player) {
        return !(clientSide ? LOCAL_DISABLED : SERVER_DISABLED).contains(player);
    }

    public static void clearLocal(Player player) { clearLocal(player.getUUID()); }
    public static void clearServer(Player player) { clearServer(player.getUUID()); }

    public static void clearLocal(UUID player) {
        LOCAL_DOWN.remove(player);
        LOCAL_DISABLED.remove(player);
    }

    public static void clearServer(UUID player) {
        SERVER_DOWN.remove(player);
        SERVER_DISABLED.remove(player);
    }

    public static void clearLocalState() {
        LOCAL_DOWN.clear();
        LOCAL_DISABLED.clear();
    }

    public static void clearServerState() {
        SERVER_DOWN.clear();
        SERVER_DISABLED.clear();
    }

    private static void update(Set<UUID> state, UUID player, boolean present) {
        if (present) state.add(player); else state.remove(player);
    }
}
