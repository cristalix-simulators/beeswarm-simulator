package dev.matswuuu.beeswarm.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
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
        eventManager.registerEventHandler(OpenFullItemEvent.class,
                event -> openFull(event.getPreviewItem().getFullShopItemElement()));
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
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_OPEN_FULL,
                FullShopItemElement.class, this::openFull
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

    private void openFull(FullShopItemElement item) {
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
        item.open();
    }

    public LargeShop getShop(String shopName) {
        return shops.get(shopName);
    }

}
