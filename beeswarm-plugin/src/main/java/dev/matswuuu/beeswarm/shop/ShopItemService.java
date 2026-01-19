package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.data.shop.ShopProduct;
import dev.matswuuu.beeswarm.data.stat.Stative;
import dev.matswuuu.beeswarm.event.user.task.UserCompleteTaskEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.data.quest.QuestRequirement;
import dev.matswuuu.beeswarm.item.equipable.EquipmentService;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.guide.GuideService;
import gg.cristalix.wada.color.palette.Palette;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShopItemService {

    ItemService itemService;
    EquipmentService equipmentService;
    BeeSwarmGamePlayerService playerService;
    GuideService guideService;

    public boolean buy(User gamePlayer, ShopProduct product, long amount) {
        var itemName = product.getItemName();
        var honeyPrice = product.getHoneyPrice();
        var itemPrice = product.getItemPrice();
        var basicAmount = product.getBasicAmount();
        var limit = product.getLimit();

        var playerItems = gamePlayer.getItems();
        if (EquipableItem.class.isAssignableFrom(itemService.getItemClass(itemName)) &&
                playerItems.containsKey(itemName)) {
            equipmentService.equipItem(gamePlayer, itemName);
            return false;
        }

        if (!ShopService.validate(gamePlayer, product, amount)) return false;

        if (limit != -1) {
            gamePlayer.getLimitedItemsPurchased().merge(itemName, amount, Long::sum);
        }

        if (-honeyPrice * amount > 0) {
            return false;
        }

        playerService.addHoney(gamePlayer, -honeyPrice * amount);
        playerService.addItems(gamePlayer, itemPrice, -1 * amount);
        var purchasedItem = playerService.addItem(gamePlayer, itemName, amount * basicAmount);

        new UserCompleteTaskEvent(gamePlayer, QuestRequirement.BUY_ITEM, itemName, amount).callEvent();

        MessageUtil.sendMessage(gamePlayer, Palette.GREEN_LIGHT, I18N.BEESWARM_SUCCESS);
        log.info("{} bought {}:{}", gamePlayer.getId(), itemName, amount);

        guideService.completeRequirement(gamePlayer, "buy-item", 1);

        if (purchasedItem instanceof EquipableItem) {
            equipmentService.equipItem(gamePlayer, itemName);
        }

        return true;
    }

}
