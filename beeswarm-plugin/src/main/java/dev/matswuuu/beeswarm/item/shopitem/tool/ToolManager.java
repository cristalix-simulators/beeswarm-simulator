package dev.matswuuu.beeswarm.item.shopitem.tool;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.event.user.stats.UserStatsChangeEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerInitializeEvent;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerSendPacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.packet.PacketHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayInArmAnimation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class ToolManager {

    Cache<UUID, Long> cooldownCache = new CacheBuilder<UUID, Long>()
            .expireAfterWrite(5, TimeUnit.SECONDS)
            .build();
    SchedulerService schedulerService;
    PollenManager pollenManager;
    FieldService fieldService;

    private void dig(User user) {
        var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        var userStats = user.getStats();
        var pollen = userStats.get(Stats.POLLEN_COLLECT);
        var patches = userStats.get(Stats.PATCHES_COLLECT);
        var color = tool.getColor();

        var blocks = tool.getPattern().getPattern().getBlocks(patches, user.getPlayer());
        for (var l : blocks) {
            var fb = fieldService.getFlowerBlock(l.getBlock());
            if (fb == null || !FlowerBlock.FLOWERS.contains(fb.getBlock().getType())) continue;

            var multiplier = color == fb.getColor() ? 2 : 1;

            fb.decrease();
            pollenManager.collectPollen(user, fb, multiplier * pollen *
                    user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<Tool> event) {
        var user = event.getGamePlayer();
        var item = event.getPreviousItem();
        if (item != null && user.getEquipment().containsKey(item.getPart()))
            new UserStatsChangeEvent(user, item.getBuffs(), -1).callEvent();

        ModTransferManager.get().send(
                ModTransferChannel.TOOL_COOLDOWN_UPDATE, user, event.getCurrentItem().getCooldown()
        );
    }

    @GenericEventHandler
    public void onAsyncGamePlayerReceivePacket(AsyncGamePlayerReceivePacketEvent<PacketPlayInArmAnimation> event) {
        var user = UserUtil.getUser(event.getPlayer());

        schedulerService.runTask(() -> {
            var uuid = user.getId();
            var next = cooldownCache.asMap().compute(uuid, (_, v) -> v == null ? 0 : v);
            var current = System.currentTimeMillis();

            if (next < current) {
                dig(user);

                var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
                var cooldown = tool.getCooldown();
                cooldownCache.put(uuid, current + cooldown);
            }
        });
    }

}

