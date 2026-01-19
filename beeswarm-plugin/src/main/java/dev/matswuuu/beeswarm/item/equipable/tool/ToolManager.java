package dev.matswuuu.beeswarm.item.equipable.tool;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.data.item.equipable.Tool;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ToolManager {

    PollenManager pollenManager;
    FieldService fieldService;

    public void dig(User gamePlayer) {
        var event = new ToolDigEvent(gamePlayer);
        event.callEvent();
        if (event.isCancelled()) return;

        var pollen = event.getPollen();
        var blocks = event.getBlocks();

        for (var block : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(block);
            if (flowerBlock == null || !fieldService.isFlower(block)) continue;

            var collected = CalculationUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.TOOL_POLLEN),
                    Set.of(),
                    pollen
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, PollenSource.BEE_ABILITY, collected);
        }
    }

    @GenericEventHandler
    public void onUserEquipShopItem(StativeEquippedEvent<Tool> event) {
        var user = event.getGamePlayer();
        var tool = event.getStative();
        var cooldown = (long) tool.getStats().get(StatName.TOOL_SPEED).multipliedValue();
        ModTransferManager.get().send(MessageChannel.TOOL_COOLDOWN_UPDATE, user, cooldown);
    }

}
