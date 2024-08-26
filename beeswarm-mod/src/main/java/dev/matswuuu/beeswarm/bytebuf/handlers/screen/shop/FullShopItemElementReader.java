package dev.matswuuu.beeswarm.bytebuf.handlers.screen.shop;

import dev.matswuuu.beeswarm.hud.top.TopBarManager;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.beeswarm.screen.inventory.InventoryScreenManager;
import dev.matswuuu.beeswarm.screen.shop.large.FullShopItemElement;
import dev.matswuuu.beeswarm.screen.shop.large.LargeShopScreenManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FullShopItemElementReader implements ByteBufReader<FullShopItemElement> {

    LargeShopScreenManager shopManager;

    @Override
    public Class<?> getType() {
        return FullShopItemElement.class;
    }

    @Override
    public FullShopItemElement read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shop = shopManager.getShop(source.readString());
        val itemName = source.readString();
        val previewItem = shop.getPreviewItem(itemName);

        val item = FullShopItemElement.builder()
                .name(itemName)
                .localizedName(previewItem.getLocalizedName())
                .characteristics(source.readStringList())
                .honeyPrice(previewItem.getHoneyPrice())
                .itemPrice(source.readMap(String.class, Integer.class))
                .build();
        item.setCanEquip(source.readBoolean());
        shop.loadItem(item);
        return item;
    }

}
