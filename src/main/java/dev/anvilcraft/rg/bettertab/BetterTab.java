package dev.anvilcraft.rg.bettertab;

import com.mojang.logging.LogUtils;
import dev.anvilcraft.rg.bettertab.tabs.MobcapsTab;
import dev.anvilcraft.rg.bettertab.tabs.TabManager;
import net.minecraft.server.MinecraftServer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;

@Mod(BetterTab.MODID)
public class BetterTab {
    public static final String MODID = "bettertab";
    public static final Logger LOGGER = LogUtils.getLogger();

    public BetterTab(@NotNull @SuppressWarnings("unused") IEventBus modEventBus, @NotNull @SuppressWarnings("unused") ModContainer modContainer) {
        NeoForge.EVENT_BUS.addListener(BetterTab::onServerTick);
        NeoForge.EVENT_BUS.addListener(BetterTab::onPlayerLoggedOut);
        NeoForge.EVENT_BUS.addListener(BetterTab::onServerStopped);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.@NotNull Post event) {
        MinecraftServer server = event.getServer();
        int interval = Math.max(1, BetterTabServerRules.betterTabUpdateInterval);
        if (server.getTickCount() % interval == 0) {
            TabManager.sendToPlayer(server);
        }
    }

    public static void onPlayerLoggedOut(PlayerEvent.@NotNull PlayerLoggedOutEvent event) {
        TabManager.onPlayerLoggedOut(event.getEntity().getUUID());
    }

    public static void onServerStopped(@NotNull ServerStoppedEvent event) {
        TabManager.clearState();
        MobcapsTab.CHUNK_COUNTS.clear();
    }
}
