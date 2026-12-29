package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.bettertab.BetterTabServerRules;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

public class TabManager {
    public static final Map<Supplier<Boolean>, Tab> TABS = new LinkedHashMap<>();
    private static final Set<UUID> SHOWN_PLAYERS = ConcurrentHashMap.newKeySet();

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

    public static @NotNull Component getTabs(MinecraftServer server, ServerPlayer player) {
        MutableComponent component = Component.literal("");
        int length = 0;
        for (Map.Entry<Supplier<Boolean>, Tab> entry : TABS.entrySet()) {
            if (!entry.getKey().get()) continue;
            if (length != 0) component.append("\n");
            length++;
            component.append(entry.getValue().getMsg(server, player));
        }

        return component;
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
                    player.setTabListFooter(Component.empty());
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
