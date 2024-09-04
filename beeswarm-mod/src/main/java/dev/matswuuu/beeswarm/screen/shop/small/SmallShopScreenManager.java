package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.screen.shop.AbstractShop;
import dev.matswuuu.beeswarm.screen.shop.ShopService;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SmallShopScreenManager implements Manager {

    TopBarManager topBarManager;
    ShopService shopService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(OpenItemEvent.class, event -> {
            val shop = event.getShop();
            if (shop instanceof SmallShop)
                open((SmallShop) shop);
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.SMALL_SHOP_PRE_OPEN,
                String.class, this::preOpen
        );
        modTransferManager.registerChannel(
                ModTransferChannel.SMALL_SHOP_LOAD,
                SmallShop.class, this::load
        );
    }

    private void preOpen(String shopName) {
        val channel = shopService.hasShop(shopName) ?
                ModTransferChannel.SMALL_SHOP_REQUEST_UPDATE_ITEM :
                ModTransferChannel.SMALL_SHOP_REQUEST_LOAD;
        ModTransferManager.get().send(channel, shopName);
    }

    private void load(SmallShop shop) {
        shopService.addShop(shop);
        open(shop);
    }

    private void open(SmallShop shop) {
        shopService.updatePurchaseStatus(shop.getItem());
        shop.getScreen().open(topBarManager.getHoney());
    }

}
