package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.api.server.TranslationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Displays C2S (received) and S2C (sent) packet rates per second in the Tab footer
 * using vanilla {@link Connection#getAverageReceivedPackets()} and {@link Connection#getAverageSentPackets()}.
 */
public class PacketsTab implements Tab {
    @Override
    public @NotNull Component getMsg(@NotNull MinecraftServer server, @NotNull ServerPlayer player) {
        Connection connection = player.connection.getConnection();
        float c2s = connection.getAverageReceivedPackets();
        float s2c = connection.getAverageSentPackets();
        ChatFormatting c2sColor = Tab.heatmapColor(c2s, 100.0D);
        ChatFormatting s2cColor = Tab.heatmapColor(s2c, 400.0D);

        return TranslationUtil.trans(
            "tab.bettertab.packets",
            Component.literal("%.1f/s".formatted(c2s)).withStyle(c2sColor),
            Component.literal("%.1f/s".formatted(s2c)).withStyle(s2cColor)
        ).withStyle(ChatFormatting.GRAY);
    }
}
