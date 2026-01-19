package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.item.equipable.tool.ToolManager;
import dev.matswuuu.beeswarm.data.item.equipable.EquipmentKey;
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
        var tool = user.<Tool>getEquipment(EquipmentKey.TOOL);
        var cooldown = (long) tool.getStats().get(StatName.TOOL_SPEED).multipliedValue();
        cooldownService.cacheExecute(user, ID,
                () -> toolManager.dig(user), cooldown, TimeUnit.MILLISECONDS);
    }

}
