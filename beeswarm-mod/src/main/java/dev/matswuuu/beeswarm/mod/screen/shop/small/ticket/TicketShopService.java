package dev.matswuuu.beeswarm.mod.screen.shop.small.ticket;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.mod.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopService;
import dev.matswuuu.beeswarm.mod.screen.shop.configuration.ClientTicketShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShopScreenManager;
import dev.matswuuu.beeswarm.mod.service.hud.bar.TopBarService;
import dev.matswuuu.beeswarm.mod.service.item.ItemService;
import dev.matswuuu.beeswarm.shop.configuration.TicketShop;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class TicketShopService implements Manager {

    TopBarService topBarService;
    ShopService shopService;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.TICKET_SHOP_LOAD,
                ClientTicketShop.class, this::load
        );
        modTransferManager.registerChannel(
                ModTransferChannel.TICKET_SHOP_UPDATE_ITEM,
                this::update
        );
    }

    private void load(ClientTicketShop shop) {
        shopService.addShop(shop);
        open(shop);
    }

    public long getAmount(TicketShop shop, long from, double honey) {
        var n = 0;
        var total = 0L;

        while (total < honey) {
            var next = shop.getHoneyPrice(from, n + 1);
            if (next > honey) break;
            total = shop.getHoneyPrice(from, n++);
        }

        return n;
    }

    private void update(AdvancedByteBuf data) {
        val shopName = data.readString();
        val shop = shopService.<ClientTicketShop>getShop(shopName);
        val purchased = data.readLong();
        shop.setPurchased(purchased);
        open(shop);
    }

    private void open(ClientTicketShop shop) {
        val purchased = shop.getPurchased();
        val max = getAmount(shop, purchased, topBarService.getHoney());
        shop.getItem().setCanPurchase(max > 0);
        shop.getScreen().open(max);
    }

}
