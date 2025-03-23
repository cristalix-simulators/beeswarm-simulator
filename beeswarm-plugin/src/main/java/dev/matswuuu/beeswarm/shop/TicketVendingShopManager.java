package dev.matswuuu.beeswarm.shop;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.event.user.shop.UserBuyShopItemEvent;
import dev.matswuuu.beeswarm.event.user.shop.UserRequestShopItemUpdateEvent;
import dev.matswuuu.beeswarm.event.user.shop.small.UserRequestSmallShopLoadEvent;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.message.MessageUtil;
import dev.matswuuu.beeswarm.service.player.BeeSwarmGamePlayerService;
import dev.matswuuu.beeswarm.shop.configuration.vending.ticket.TicketVendingShop;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TicketVendingShopManager {

    BeeSwarmGamePlayerService playerService;

    private long getPrice(TicketVendingShop ticketVendingShop,
                          User gamePlayer,
                          long amount) {
        var ticketsPurchased = gamePlayer.getLimitedItemsPurchased()
                .getOrDefault(ItemName.TICKET, 0L);
        var a1 = ticketVendingShop.getA1();
        var d = ticketVendingShop.getD();
        var n = ticketsPurchased + amount;
        return a1 + (n - 1) * d;
    }

    @GenericEventHandler
    public void onUserRequestSmallShopLoad(UserRequestSmallShopLoadEvent<TicketVendingShop> event) {
//        event.setHoneyPrices(getPrice(event.getGamePlayer()));
    }

    @GenericEventHandler
    public void onUserRequestShopItemUpdate(UserRequestShopItemUpdateEvent<TicketVendingShop> event) {
//        event.setHoneyPrice(getPrice(event.getGamePlayer()));
    }

    @GenericEventHandler
    public void onUserBuyItem(UserBuyShopItemEvent<TicketVendingShop> event) {
        event.setCancelled(true);

        var gamePlayer = event.getGamePlayer();
        var shop = event.getShop();
        var amount = event.getAmount();
        var totalPrice = getPrice(shop, gamePlayer, amount);

        if (gamePlayer.getHoney() < totalPrice) {
            MessageUtil.sendMessage(gamePlayer, I18N.BEESWARM_SHOP_NOTENOUGHHONEY);
            return;
        }

        playerService.addHoney(gamePlayer, -totalPrice);
//        playerService.addItem(gamePlayer, shop.getItem().getItemName(), amount);
    }

}
