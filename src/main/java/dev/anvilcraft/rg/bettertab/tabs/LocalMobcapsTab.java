package dev.anvilcraft.rg.bettertab.tabs;

import dev.anvilcraft.rg.api.server.TranslationUtil;
import dev.anvilcraft.rg.bettertab.BetterTabServerRules;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;

/**
 * Displays per-player 128-block radius local mobcaps in the Tab footer.
 */
public class LocalMobcapsTab implements Tab {
    private static final double LOCAL_RADIUS = 128.0D;
    private static final double LOCAL_RADIUS_SQ = LOCAL_RADIUS * LOCAL_RADIUS;

    @Override
    public @NotNull Component getMsg(@NotNull MinecraftServer server, @NotNull ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel level)) {
            return Component.empty();
        }
        EnumMap<MobCategory, Integer> counts = new EnumMap<>(MobCategory.class);
        for (MobCategory category : MobcapsTab.cachedMobCategories()) {
            counts.put(category, 0);
        }

        AABB box = player.getBoundingBox().inflate(LOCAL_RADIUS);
        for (Entity entity : level.getEntities(player, box, e -> e instanceof Mob mob && mob.isAlive() && !mob.isPersistenceRequired() && !mob.requiresCustomPersistence())) {
            if (entity.distanceToSqr(player) > LOCAL_RADIUS_SQ) {
                continue;
            }
            MobCategory category = entity.getType().getCategory();
            counts.merge(category, 1, Integer::sum);
        }

        MutableComponent literal = TranslationUtil.trans("tab.bettertab.local_mobcaps")
            .withStyle(ChatFormatting.GRAY)
            .append(Component.literal(" "));
        int length = 0;
        for (MobCategory category : MobcapsTab.cachedMobCategories()) {
            if (category == MobCategory.MISC && BetterTabServerRules.mobcapsDisplayIgnoreMisc) {
                continue;
            }
            int cur = counts.getOrDefault(category, 0);
            int max = category.getMaxInstancesPerChunk();
            ChatFormatting color = Tab.heatmapColor(cur, Math.max(1, max));
            ChatFormatting mobColor = Tab.creatureTypeColor(category);
            if (length != 0) {
                literal.append(Component.literal(", ").withStyle(ChatFormatting.GRAY));
            }
            literal.append(Component.literal(String.valueOf(cur)).withStyle(color))
                .append(Component.literal("/").withStyle(ChatFormatting.GRAY))
                .append(Component.literal(String.valueOf(max)).withStyle(mobColor));
            length++;
        }
        return literal;
    }
}
