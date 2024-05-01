package org.matswuuu.shop;

import ru.cristalix.enginex.util.ModTransfer;

public class ShopManager {

    public ShopManager() {
        ModTransfer.registerChannel("bss:shop_open", data -> new Shop().open());
    }

}
