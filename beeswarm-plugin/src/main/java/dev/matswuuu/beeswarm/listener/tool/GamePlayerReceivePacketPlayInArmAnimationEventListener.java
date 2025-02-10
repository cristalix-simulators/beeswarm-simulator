package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.item.shopitem.tool.Tool;
import dev.matswuuu.beeswarm.item.shopitem.tool.ToolManager;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.library.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.scheduler.SchedulerService;
import dev.matswuuu.sprukkit.library.service.cooldown.CooldownService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.PacketPlayInArmAnimation;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GamePlayerReceivePacketPlayInArmAnimationEventListener {

    private static final String ID = "tool-dig";

    ToolManager toolManager;
    SchedulerService schedulerService;
    CooldownService cooldownService;

    @GenericEventHandler
    public void onEvent(AsyncGamePlayerReceivePacketEvent<PacketPlayInArmAnimation> event) {
        var user = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        var cooldown = tool.getCooldown();
        cooldownService.cacheExecute(user, ID,
                () -> schedulerService.runTask(() -> toolManager.dig(user)),
                cooldown, TimeUnit.MILLISECONDS);
    }

}
