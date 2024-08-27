package dev.matswuuu.beeswarm.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.event.screen.shop.BuyItemEvent;
import dev.matswuuu.beeswarm.event.screen.shop.OpenFullItemEvent;
import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LargeShopScreenManager implements Manager {

    Map<String, LargeShop> shops = new HashMap<>();
    ItemManager itemManager;
    TopBarManager topBarManager;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(OpenFullItemEvent.class, event ->
                ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE_ITEM,
                        event.getShop().getName(),
                        event.getPreviewItem().getName()
                )
        );
        eventManager.registerEventHandler(BuyItemEvent.class, event -> {
            val itemName = event.getItemName();
            shops.entrySet().stream()
                    .filter(e -> e.getValue().getPreviewItem(itemName) != null)
                    .findFirst()
                    .map(Map.Entry::getKey)
                    .ifPresent(shopName -> ModTransferManager.get().send(
                            ModTransferChannel.SHOP_BUY, shopName, itemName));
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_PRE_OPEN,
                String.class, this::preOpen
        );
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW,
                LargeShop.class, this::loadPreview
        );
        modTransferManager.registerContextChannel(
                ModTransferChannel.LARGE_SHOP_OPEN_FULL,
                this::openFull
        );
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_UPDATE_ITEM,
                this::updateItem
        );
    }

    private void preOpen(String shopName) {
        if (shops.containsKey(shopName)) openPreview(shops.get(shopName));
        else ModTransferManager.get().send(
                ModTransferChannel.LARGE_SHOP_REQUEST_PREVIEW, shopName);
    }

    private void loadPreview(LargeShop shop) {
        shops.put(shop.getName(), shop);
        openPreview(shop);
    }

    private void openPreview(LargeShop shop) {
        shop.getScreen().openPreview();
    }

    private void openFull(ByteBufHandlerService byteBufHandlerService,
                          AdvancedByteBuf data) {
        val shop = shops.get(data.readString());
        val itemName = data.readString();
        val previewItem = shop.getPreviewItem(itemName);

        val item = FullShopItemElement.builder()
                .name(itemName)
                .localizedName(previewItem.getLocalizedName())
                .characteristics(data.readStringList())
                .honeyPrice(previewItem.getHoneyPrice())
                .itemPrice(data.readMap(String.class, Long.class))
                .limitReached(data.readBoolean())
                .build();
        item.setCanEquip(data.readBoolean());
        previewItem.setFullShopItemElement(item);

        openFull(shop, item);
    }

    private void updateItem(AdvancedByteBuf data) {
        val shop = shops.get(data.readString());
        val itemName = data.readString();
        val item = shop.getPreviewItem(itemName).getFullShopItemElement();
        item.setLimitReached(data.readBoolean());
        item.setCanEquip(data.readBoolean());

        openFull(shop, item);
    }

    private void openFull(LargeShop shop, FullShopItemElement item) {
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

        shop.getScreen().openFull(item);
    }

}
