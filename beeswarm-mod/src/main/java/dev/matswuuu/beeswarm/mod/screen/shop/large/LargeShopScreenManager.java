package dev.matswuuu.beeswarm.mod.screen.shop.large;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.entity.token.TokenReader;
import dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.shop.LargeShopReader;
import dev.matswuuu.beeswarm.mod.event.screen.shop.large.PreOpenFullItemEvent;
import dev.matswuuu.beeswarm.mod.event.screen.shop.OpenItemEvent;
import dev.matswuuu.beeswarm.mod.screen.shop.AbstractItemElement;
import dev.matswuuu.beeswarm.mod.screen.shop.ShopService;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.ByteBufHandlerService;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class LargeShopScreenManager implements Manager {

    ShopService shopService;

    @Override
    public void registerEvents(EventManager eventManager) {
        eventManager.registerEventHandler(PreOpenFullItemEvent.class, event ->
                ModTransferManager.get().send(ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE_ITEM,
                        event.getShop().getName(),
                        event.getPreviewItem().getName()
                )
        );
        eventManager.registerEventHandler(OpenItemEvent.class, event -> {
            val shop = event.getShop();
            if (shop instanceof LargeShop)
                openFull((LargeShop) shop, shop.getItem(event.getItemName()));
        });
    }

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_PRE_OPEN,
                String.class, this::preOpen
        );
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_UPDATE,
                this::update
        );
        modTransferManager.registerChannel(
                ModTransferChannel.LARGE_SHOP_OPEN_PREVIEW,
                LargeShop.class, this::loadPreview
        );
        modTransferManager.registerContextChannel(
                ModTransferChannel.LARGE_SHOP_OPEN_FULL,
                this::loadFull
        );
    }

    @Override
    public void registerByteBufHandlers(ByteBufHandlerService byteBufHandlerService) {
        byteBufHandlerService.registerHandlers(new LargeShopReader());
    }

    private void preOpen(String shopName) {
        val channel = shopService.hasShop(shopName) ?
                ModTransferChannel.LARGE_SHOP_REQUEST_UPDATE :
                ModTransferChannel.LARGE_SHOP_REQUEST_PREVIEW;
        ModTransferManager.get().send(channel, shopName);
    }

    private void update(AdvancedByteBuf data) {
        val shopName = data.readString();
        val shop = (LargeShop) shopService.getShop(shopName);
        val equippedItems = data.readStringSet();

        for (val previewItem : shop.getPreviewItems()) {
            val fullItem = previewItem.getFullShopItemElement();
            if (fullItem != null)
                fullItem.setAlreadyEquipped(equippedItems.contains(fullItem.getName()));
        }

        openPreview(shop);
    }

    private void loadPreview(LargeShop shop) {
        shopService.addShop(shop);
        openPreview(shop);
    }

    private void openPreview(LargeShop shop) {
        shop.getScreen().openPreview();
    }

    private void loadFull(ByteBufHandlerService byteBufHandlerService,
                          AdvancedByteBuf data) {
        LargeShop shop = shopService.getShop(data.readString());
        val itemName = data.readString();
        val previewItem = shop.getPreviewItem(itemName);

        val item = FullShopItemElement.builder()
                .name(itemName)
                .localizedName(previewItem.getLocalizedName())
                .honeyPrice(data.readLong())
                .characteristics(data.readStringList())
                .itemPrice(data.readMap(String.class, Long.class))
                .limitReached(data.readBoolean())
                .alreadyEquipped(data.readBoolean())
                .build();
        item.setCanEquip(data.readBoolean());
        previewItem.setFullShopItemElement(item);

        openFull(shop, item);
    }

    private void openFull(LargeShop shop, AbstractItemElement item) {
        shopService.updatePurchaseStatus(item);
        shop.getScreen().openFull(item);
    }

}
