package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.api.server.TranslationUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

/**
 * Displays JVM heap memory usage (used / max MB) in the Tab footer.
 */
public class MemoryTab implements Tab {
    private static final long BYTES_PER_MB = 1024L * 1024L;

    @Override
    public @NotNull Component getMsg(@NotNull MinecraftServer server, @NotNull ServerPlayer player) {
        Runtime runtime = Runtime.getRuntime();
        long maxBytes = runtime.maxMemory();
        long totalBytes = runtime.totalMemory();
        long usedBytes = totalBytes - runtime.freeMemory();

        long usedMb = usedBytes / BYTES_PER_MB;
        long maxMb = Math.max(1L, maxBytes / BYTES_PER_MB);
        ChatFormatting memColor = Tab.heatmapColor(usedMb, maxMb);

        return TranslationUtil.trans(
            "tab.bettertab.memory",
            Component.literal(usedMb + "MB").withStyle(memColor),
            Component.literal(maxMb + "MB").withStyle(ChatFormatting.WHITE)
        ).withStyle(ChatFormatting.GRAY);
    }
}
