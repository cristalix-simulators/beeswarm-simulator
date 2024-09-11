package dev.matswuuu.beeswarm.item.shopitem.tool;

import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.field.FlowerBlock;
import dev.matswuuu.beeswarm.user.UserService;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.command.annotations.validation.Sender;
import dev.matswuuu.sprukkit.library.modtransfer.annotations.MessageHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Material;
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
    UserService userService;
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
            userService.collectPollen(user, fb, multiplier * pollen *
                    user.getStats().get(Stats.TOOL_POLLEN));
        }
    }

    @MessageHandler(ModTransferChannel.CLICK)
    public void click(@Sender User user) {
        var uuid = user.getId();
        var next = cooldownCache.asMap().compute(uuid, (_, v) -> v == null ? 0 : v);
        var current = System.currentTimeMillis();

        if (next < current) {
            dig(user);

            var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
            var cooldown = tool.getCooldown();
            cooldownCache.put(uuid, current + cooldown);
        }
    }

}

