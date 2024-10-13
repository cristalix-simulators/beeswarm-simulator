package dev.matswuuu.beeswarm.mod.screen.shop;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.mod.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.mod.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.mod.item.ItemManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.module.ManagerInjector;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ShopService implements Manager {

    Map<String, AbstractShop> shops = new HashMap<>();
    ItemManager itemManager = ManagerInjector.getInstance().get(ItemManager.class);
    TopBarManager topBarManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(BuyItemEvent.class, event -> {
            val itemName = event.getItemName();
            shops.values().stream()
                    .filter(v -> v.hasItem(itemName))
                    .findFirst()
                    .ifPresent(shop -> ModTransferManager.get().send(
                            ModTransferChannel.SHOP_BUY, shop.getName(), itemName, event.getAmount()));
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.SHOP_UPDATE_ITEM,
                this::updateItem
        );
    }

    private void updateItem(AdvancedByteBuf data) {
        val shop = shops.get(data.readString());
        val itemName = data.readString();
        val item = shop.getItem(itemName);
        item.setLimitReached(data.readBoolean());
        item.setCanEquip(data.readBoolean());
        if (data.isReadable()) item.setHoneyPrice(data.readLong());

        new OpenItemEvent<>(shop, itemName).call();
    }

    public void addShop(AbstractShop shop) {
        shops.put(shop.getName(), shop);
    }

    @SuppressWarnings("unchecked")
    public <T extends AbstractShop> T getShop(String shopName) {
        return (T) shops.get(shopName);
    }

    public boolean hasShop(String shopName) {
        return shops.containsKey(shopName);
    }

    public void updatePurchaseStatus(AbstractItemElement item) {
        val itemPrice = item.getItemPrice();
        val userItems = itemManager.getItemMap();
        val missingItems = itemPrice.entrySet().stream()
                .filter(e -> {
                    val itemName = e.getKey();
                    return !userItems.containsKey(itemName) ||
                            userItems.get(itemName).getAmount() < e.getValue();
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toSet());

        val isEnoughHoney = topBarManager.getHoney() >= item.getHoneyPrice();
        item.setCanPurchase(missingItems.isEmpty() && isEnoughHoney, missingItems, isEnoughHoney);
    }

}
