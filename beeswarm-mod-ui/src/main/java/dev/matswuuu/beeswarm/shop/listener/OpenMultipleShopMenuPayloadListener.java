package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.shop.OpenMultipleShopMenuPayload;
import dev.matswuuu.beeswarm.payload.shop.OpenSingleShopMenuPayload;
import dev.matswuuu.beeswarm.shop.multiple.MultipleShopMenu;
import dev.matswuuu.beeswarm.shop.multiple.TestMS;
import dev.matswuuu.beeswarm.shop.single.SingleProductElement;
import dev.matswuuu.beeswarm.shop.single.SingleShopMenu;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class OpenMultipleShopMenuPayloadListener
        implements PayloadListener<OpenMultipleShopMenuPayload> {

    @Override
    public Class<OpenMultipleShopMenuPayload> getObjectType() {
        return OpenMultipleShopMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.MULTIPLE_SHOP_OPEN;
    }

    @Override
    public void onMessageReceived(OpenMultipleShopMenuPayload payload) {
        val shopName = payload.getShopName();
        val products = payload.getProducts();
        val playerItems = payload.getPlayerItems();
        val playerHoney = payload.getPlayerHoney();
        val limitMap = payload.getLimitMap();

        val screen = Enginex.getCurrentScreen();
        MultipleShopMenu menu;
        if (screen instanceof MultipleShopMenu) {
            menu = (MultipleShopMenu) screen;
        } else {
            menu = new MultipleShopMenu(products);
            new TestMS(products).open();
//            menu.openPreview();
        }

//        menu.updateHoney(playerHoney);
//        menu.getElement().update(product, playerItems, playerHoney, limitReached);
    }

}
