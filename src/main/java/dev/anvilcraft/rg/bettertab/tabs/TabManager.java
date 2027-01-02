package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.bettertab.BetterTabServerRules;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Method;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class TabManager {
    public static final Map<Supplier<Boolean>, Tab> TABS = new LinkedHashMap<>();
    private static final Set<UUID> SHOWN_PLAYERS = ConcurrentHashMap.newKeySet();
    private static boolean carpetLoggersLookupDone = false;
    private static @Nullable Method carpetLoggersFooterMethod = null;

    static {
        TABS.put(() -> BetterTabServerRules.showTps, new TpsTab());
        TABS.put(() -> BetterTabServerRules.showMobcaps, new MobcapsTab());
        TABS.put(() -> BetterTabServerRules.showLocalMobcaps, new LocalMobcapsTab());
        TABS.put(() -> BetterTabServerRules.showMemory, new MemoryTab());
        TABS.put(() -> BetterTabServerRules.showPackets, new PacketsTab());
        TABS.put(
            () -> !BetterTabServerRules.customTabLine.equals("none"),
            (s, p) -> Component.literal(BetterTabServerRules.customTabLine.replace("&&", "§"))
        );
    }

    public static boolean shouldShow() {
        for (Supplier<Boolean> supplier : TABS.keySet()) if (supplier.get()) return true;
        return false;
    }

    /**
     * Used by optional sibling mods (e.g., CarpetLoggers) to avoid overwriting the Tab footer.
     */
    public static boolean isManagingFooter() {
        return shouldShow();
    }

    public static @NotNull Component getTabs(MinecraftServer server, ServerPlayer player) {
        MutableComponent component = Component.literal("");
        int length = 0;
        for (Map.Entry<Supplier<Boolean>, Tab> entry : TABS.entrySet()) {
            if (!entry.getKey().get()) continue;
            if (length != 0) component.append("\n");
            length++;
            component.append(entry.getValue().getMsg(server, player));
        }

        for (Component extra : getCarpetLoggersTabLines(server, player)) {
            if (length != 0) component.append("\n");
            length++;
            component.append(extra);
        }

        return component;
    }

    @SuppressWarnings("unchecked")
    private static @NotNull List<Component> getCarpetLoggersTabLines(MinecraftServer server, ServerPlayer player) {
        Method method = resolveCarpetLoggersFooterMethod();
        if (method == null) {
            return List.of();
        }
        try {
            Object result = method.invoke(null, server, player);
            if (result instanceof List<?> list) {
                return (List<Component>) list;
            }
        } catch (ReflectiveOperationException ignored) {
            carpetLoggersFooterMethod = null;
        }
        return List.of();
    }

    private static @Nullable Method resolveCarpetLoggersFooterMethod() {
        if (carpetLoggersLookupDone) {
            return carpetLoggersFooterMethod;
        }
        carpetLoggersLookupDone = true;
        if (!ModList.get().isLoaded("carpet_loggers")) {
            return null;
        }
        try {
            Class<?> clazz = Class.forName("dev.anvilcraft.rg.carpetloggers.logger.HudLoggers");
            carpetLoggersFooterMethod = clazz.getMethod("getTabListFooterLines", MinecraftServer.class, ServerPlayer.class);
        } catch (ReflectiveOperationException ignored) {
            carpetLoggersFooterMethod = null;
        }
        return carpetLoggersFooterMethod;
    }

    public static void sendToPlayer(@NotNull MinecraftServer server) {
        if (shouldShow()) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                player.setTabListFooter(TabManager.getTabs(server, player));
                SHOWN_PLAYERS.add(player.getUUID());
            }
        } else if (!SHOWN_PLAYERS.isEmpty()) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (SHOWN_PLAYERS.remove(player.getUUID())) {
                    List<Component> carpetLines = getCarpetLoggersTabLines(server, player);
                    if (carpetLines.isEmpty()) {
                        player.setTabListFooter(Component.empty());
                    } else {
                        MutableComponent footer = Component.empty();
                        for (int i = 0; i < carpetLines.size(); i++) {
                            if (i > 0) footer.append("\n");
                            footer.append(carpetLines.get(i));
                        }
                        player.setTabListFooter(footer);
                    }
                }
            }
            SHOWN_PLAYERS.clear();
        }
    }

    public static void onPlayerLoggedOut(@NotNull UUID playerId) {
        SHOWN_PLAYERS.remove(playerId);
    }

    public static void clearState() {
        SHOWN_PLAYERS.clear();
    }
}
