package org.matswuuu.shop.singleshop;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashMap;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SingleShopManager {

    public SingleShopManager() {
        ModTransfer.registerChannel("bss:singleshop_open", this::open);
    }

    private void open(ModTransfer data) {
        val shopName = data.readString();
        val title = data.readString();
        val description = data.readString();
        val imageUrl = data.readString();
        val honeyCost = data.readString();
        val itemCost = new HashMap<String, Integer>();
        while (data.isReadable())
            itemCost.put(data.readString(), data.readInt());

        new SingleShopScreen(shopName, title, description, imageUrl, honeyCost, itemCost).open();
    }

}
