package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.shop.OpenSingleShopMenuPayload;
import dev.matswuuu.beeswarm.shop.single.SingleProductElement;
import dev.matswuuu.beeswarm.shop.single.SingleShopMenu;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class OpenSingleShopMenuPayloadListener
        implements PayloadListener<OpenSingleShopMenuPayload> {

    @Override
    public Class<OpenSingleShopMenuPayload> getObjectType() {
        return OpenSingleShopMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.SINGLE_SHOP_OPEN;
    }

    @Override
    public void onMessageReceived(OpenSingleShopMenuPayload payload) {
        val shopName = payload.getShopName();
        val product = payload.getProduct();
        val playerItems = payload.getPlayerItems();
        val playerHoney = payload.getPlayerHoney();
        val limitReached = payload.isLimitReached();

        val screen = Enginex.getCurrentScreen();
        SingleShopMenu menu;
        if (screen instanceof SingleShopMenu) {
            menu = (SingleShopMenu) screen;
        } else {
            menu = new SingleShopMenu(new SingleProductElement(shopName, product));
            menu.open();
        }

        menu.updateHoney(playerHoney);
        menu.getElement().update(product, playerItems, playerHoney, limitReached);
    }

}
