package dev.matswuuu.beeswarm.item.equipable;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import gg.cristalix.wada.color.palette.Palette;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class EquipmentService {

    public void equipItem(User gamePlayer, String itemId) {
        var equipableItem = gamePlayer.<EquipableItem>getItem(itemId);
        if (equipableItem == null) {
            log.warn("VIOLATION. Player {} equipped item {} that he does not have", gamePlayer.getId(), itemId);
            return;
        }

        // Check if item is already equipped to avoid stat dupe
        var equippedItem = gamePlayer.getEquipment(equipableItem.getPart());
        if (equipableItem.equals(equippedItem)) return;

        new StativeEquippedEvent<>(gamePlayer, equipableItem).callEvent();
        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.EQUIP_ITEM, itemId, 1).callEvent();

        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, "beeswarm.shop.playerquipeditem");
        log.info("{} equipped {}", gamePlayer.getId(), itemId);
    }

}
