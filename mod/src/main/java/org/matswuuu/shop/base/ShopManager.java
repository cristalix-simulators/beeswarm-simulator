package org.matswuuu.shop.base;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.shop.base.data.Shop;
import org.matswuuu.shop.base.data.ShopItem;
import org.matswuuu.utils.AdvancedModTransfer;
import org.matswuuu.utils.Utils;

import java.util.HashMap;
import java.util.Map;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ShopManager implements InitializableManager {

    Map<String, Shop> loadedShops = new HashMap<>();

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:shop_pre_open", this::preOpen);
        AdvancedModTransfer.registerChannel("bss:shop_preview_open", this::openPreview);
        AdvancedModTransfer.registerChannel("bss:shop_open_item", this::open);
        AdvancedModTransfer.registerChannel("bss:shop_update_item", this::updateItem);
    }

    private void preOpen(AdvancedModTransfer data) {
        val name = data.readString();

        if (loadedShops.containsKey(name))
            loadedShops.get(name).openPreviewScreen();
        else
            new AdvancedModTransfer()
                    .writeString(name)
                    .send("bss:request_preview");
    }

    private void openPreview(AdvancedModTransfer data) {
        val name = data.readString();
        val shop = new Shop(name);

        while (data.isReadable()) {
            val index = data.readInt();
            val localizedName = data.readString();
            val price = data.readLong();
            val itemStack = data.readItem();

            shop.addPreviewItem(index, localizedName, Utils.formatNumber(price), itemStack);
        }

        shop.openPreviewScreen();
        loadedShops.put(name, shop);
    }

    private void open(AdvancedModTransfer data) {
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

    private void updateItem(AdvancedModTransfer data) {
        val name = data.readString();
        val childIndex = data.readInt();
        val purchased = data.readBoolean();

        val shop = loadedShops.get(name);
        val item = (ShopItem) shop.getItems().get(childIndex);
        item.setPurchased(purchased);

        shop.openItemScreen(item);
    }
    
}
