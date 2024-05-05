package org.matswuuu.shop;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.shop.data.Shop;
import org.matswuuu.shop.data.ShopItem;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShopManager {

    Map<String, Shop> loadedShops = new HashMap<>();

    public ShopManager() {
        ModTransfer.registerChannel("bss:shop_pre_open", this::preOpen);
        ModTransfer.registerChannel("bss:shop_preview_open", this::openPreview);
        ModTransfer.registerChannel("bss:shop_open_item", this::open);
        ModTransfer.registerChannel("bss:shop_update_item", this::updateItem);
    }

    private void preOpen(ModTransfer data) {
        val name = data.readString();

        if (loadedShops.containsKey(name))
            loadedShops.get(name).openPreviewScreen();
        else
            new ModTransfer()
                    .writeString(name)
                    .send("bss:request_preview");
    }

    private void openPreview(ModTransfer data) {
        val name = data.readString();
        val shop = new Shop(name);

        while (data.isReadable()) {
            val index = data.readInt();
            val localizedName = data.readString();
            val price = data.readString();
            val itemStack = data.readItem();

            shop.addPreviewItem(index, localizedName, price, itemStack);
        }

        shop.openPreviewScreen();
        loadedShops.put(name, shop);
    }

    private void open(ModTransfer data) {
        val name = data.readString();
        val childIndex = data.readInt();
        val description = data.readString();
        val purchased = data.readBoolean();
        val cost = new HashMap<String, Integer>();
        while (data.isReadable())
            cost.put(data.readString(), data.readInt());

        val shop = loadedShops.get(name);
        val item = shop.addItem(childIndex, description, cost, purchased);

        shop.openItemScreen(item);
    }

    private void updateItem(ModTransfer data) {
        val name = data.readString();
        val childIndex = data.readInt();
        val purchased = data.readBoolean();

        val shop = loadedShops.get(name);
        val item = (ShopItem) shop.getItems().get(childIndex);
        item.setPurchased(purchased);

        shop.openItemScreen(item);
    }

}
