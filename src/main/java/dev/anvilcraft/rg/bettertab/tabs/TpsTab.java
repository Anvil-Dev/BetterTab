package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.api.server.TranslationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TimeUtil;
import org.jetbrains.annotations.NotNull;

public class TpsTab implements Tab {
    public @NotNull Component getMsg(@NotNull MinecraftServer server, @NotNull ServerPlayer player) {
        double MSPT = ((double) server.getAverageTickTimeNanos()) / TimeUtil.NANOSECONDS_PER_MILLISECOND;
        ServerTickRateManager trm = server.tickRateManager();
        double targetMspt = trm.millisecondsPerTick();
        double TPS;
        if (trm.isFrozen()) {
            TPS = 0.0D;
        } else {
            double denom = Math.max(trm.isSprinting() ? 0.0D : targetMspt, MSPT);
            TPS = denom > 0.0D ? (1000.0D / denom) : (targetMspt > 0.0D ? (1000.0D / targetMspt) : 20.0D);
        }
        ChatFormatting tpsColor = Tab.heatmapColor(MSPT, targetMspt);
        return TranslationUtil.trans(
                "tab.bettertab.tps",
                Component.literal("%.1f".formatted(TPS)).withStyle(tpsColor),
                Component.literal("%.1f".formatted(MSPT)).withStyle(tpsColor)
            )
            .withStyle(ChatFormatting.GRAY);
    }
}
