package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.configuration.vending.ticket.TicketVendingShop;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TicketVendingShopManager {

    BeeSwarmGamePlayerService playerService;


    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<TicketVendingShop> event) {
        event.setCancelled(true);

        var shop = event.getShop();
        var gamePlayer = event.getGamePlayer();
        ModTransferManager.get().send(ModTransferChannel.TICKET_SHOP_LOAD, gamePlayer,
                shop.getName(),
                shop.getStart(),
                shop.getStep(),
                gamePlayer.getLimitedItemsPurchased().getOrDefault(ItemName.TICKET, 0L)
        );
    }

    @GenericEventHandler
    public void onUserRequestShopItemUpdate(UserRequestShopItemUpdateEvent<TicketVendingShop> event) {
        event.setCancelled(true);

        var gamePlayer = event.getGamePlayer();
        var shop = event.getShop();

        ModTransferManager.get().send(ModTransferChannel.TICKET_SHOP_UPDATE_ITEM, gamePlayer,
            shop.getName(),
            gamePlayer.getLimitedItemsPurchased().getOrDefault(ItemName.TICKET, 0L)
        );
    }

    @GenericEventHandler
    public void onUserBuyItem(UserBuyShopItemEvent<TicketVendingShop> event) {
        event.setCancelled(true);

        var gamePlayer = event.getGamePlayer();
        var shop = event.getShop();
        var amount = event.getAmount();

        var limitedItems = gamePlayer.getLimitedItemsPurchased();
        var purchased = limitedItems.getOrDefault(ItemName.TICKET, 0L);
        var totalPrice = shop.getHoneyPrice(purchased, amount);

        if (gamePlayer.getHoney() < totalPrice) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        limitedItems.merge(ItemName.TICKET, amount, Long::sum);

        playerService.addHoney(gamePlayer, -totalPrice);
        playerService.addItem(gamePlayer, ItemName.TICKET, amount);
    }

}
