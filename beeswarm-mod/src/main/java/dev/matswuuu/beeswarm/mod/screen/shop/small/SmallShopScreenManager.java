package dev.matswuuu.beeswarm.mod.screen.shop.small;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.shop.SmallShopReader;
import dev.matswuuu.beeswarm.mod.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.mod.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopService;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.Switcher;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SmallShopScreenManager implements Manager {

    ItemManager itemManager = BeanInjector.getInstance().get(ItemManager.class);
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

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new SmallShopReader());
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
        amountSwitcher.setSelected(0);

        val amounts = item.getAmounts();
        for (int i = 0; i < amounts.size(); i++) {
            val amount = amounts.get(i);
            val isEnoughHoney = topBarManager.getHoney() >= honeyPrice * amount;
            val isEnoughItems = itemPrice.entrySet().stream()
                    .allMatch(e -> {
                        val inventoryItem = itemManager.getItem(e.getKey());
                        return inventoryItem != null && inventoryItem.getAmount() >= e.getValue() * amount;
                    });

            amountSwitcher.getElement(i).setActive(isEnoughHoney && isEnoughItems);
        }

        var total = honeyPrice <= 0 ? 1 : (long) topBarManager.getHoney() / honeyPrice;
        if (!itemPrice.isEmpty()) {
            total = itemPrice.entrySet().stream()
                    .mapToLong(e -> {
                        val inventoryItem = itemManager.getItem(e.getKey());
                        return inventoryItem == null ? 0 : inventoryItem.getAmount() / e.getValue();
                    })
                    .min()
                    .orElse(0);
        }

        shop.getScreen().open(total);
    }

}
