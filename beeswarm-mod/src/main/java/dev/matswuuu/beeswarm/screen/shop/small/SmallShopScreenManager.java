package dev.matswuuu.beeswarm.screen.shop.small;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.beeswarm.screen.shop.AbstractShop;
import dev.matswuuu.beeswarm.screen.shop.ShopService;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.Switcher;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SmallShopScreenManager implements Manager {

    ItemManager itemManager;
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

        val item = shop.getItem();
        val honeyPrice = item.getHoneyPrice();
        val itemPrice = item.getItemPrice();

        val amountSwitcher = item.getElementById("amount-switcher", Switcher.class);
        val amounts = item.getAmounts();
        for (int i = 0; i < amounts.size(); i++) {
            val amount = amounts.get(i);
            val isEnoughHoney = topBarManager.getHoney() > honeyPrice * amount;
            val isEnoughItems = itemPrice.entrySet().stream()
                    .allMatch(e -> {
                        val inventoryItem = itemManager.getItem(e.getKey());
                        return inventoryItem != null && inventoryItem.getAmount() >= e.getValue() * amount;
                    });

            amountSwitcher.getElement(i).setActive(isEnoughHoney && isEnoughItems);
        }

        val isEnoughItems = itemPrice.entrySet().stream()
                .allMatch(e -> {
                    val inventoryItem = itemManager.getItem(e.getKey());
                    return inventoryItem != null && inventoryItem.getAmount() >= e.getValue();
                });
        var total = !isEnoughItems ? 0 : itemPrice.entrySet().stream()
                .mapToLong(e -> {
                    val inventoryItem = itemManager.getItem(e.getKey());
                    return  inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
                })
                .min()
                .orElse(0);
        total = Math.min(total, (long) topBarManager.getHoney() / honeyPrice);

        shop.getScreen().open(total);
    }

}
