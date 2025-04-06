package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.item.eqipable.tool.Tool;
import dev.matswuuu.beeswarm.item.eqipable.tool.ToolManager;
import dev.matswuuu.beeswarm.stat.StatName;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.event.packet.AsyncGamePlayerReceivePacketEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.service.cooldown.CooldownService;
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
    CooldownService cooldownService;

    @GenericEventHandler
    public void onEvent(AsyncGamePlayerReceivePacketEvent<PacketPlayInArmAnimation> event) {
        var user = GamePlayerUtil.getGamePlayer(event.getPlayer());
        var tool = (Tool) user.getEquipment().get(Equipment.TOOL);
        var cooldown = tool.getStats().get(StatName.TOOL_SPEED).longValue();
        cooldownService.cacheExecute(user, ID,
                () -> toolManager.dig(user), cooldown, TimeUnit.MILLISECONDS);
    }

}
