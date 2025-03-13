package dev.matswuuu.beeswarm.item.shopitem.tool;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.beeswarm.event.user.item.shopitem.UserEquipShopItemEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.PollenUtil;
import dev.matswuuu.beeswarm.utils.StatUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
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
        var tool = (Tool) gamePlayer.getEquipment().get(Equipment.TOOL);
        var color = tool.getColor();

        var event = new ToolDigEvent(gamePlayer);
        event.callEvent();
        if (event.isCancelled()) return;

        var pollen = event.getPollen();
        var blocks = event.getBlocks();

        for (var block : blocks) {
            var flowerBlock = fieldService.getFlowerBlock(block);
            if (flowerBlock == null || !fieldService.isFlower(block)) continue;

            var collected = PollenUtil.calculate(
                    gamePlayer,
                    Map.of(),
                    Set.of(StatName.TOOL_POLLEN),
                    Set.of(color == flowerBlock.getColor() ? 2D : 1D),
                    pollen
            );
            pollenManager.collectPollen(gamePlayer, flowerBlock, collected);
        }
    }

    @GenericEventHandler
    public void onUserEquipShopItem(UserEquipShopItemEvent<Tool> event) {
        var user = event.getGamePlayer();
        var item = event.getPreviousItem();
        if (item != null && user.getEquipment().containsKey(item.getPart()))
            StatUtil.merge(user, item.getBuffs(), -1);

        ModTransferManager.get().send(
                ModTransferChannel.TOOL_COOLDOWN_UPDATE, user, event.getCurrentItem().getCooldown());
    }

}
