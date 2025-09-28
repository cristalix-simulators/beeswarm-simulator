package dev.matswuuu.beeswarm.shop.listener;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.payload.shop.OpenTicketShopMenuPayload;
import dev.matswuuu.beeswarm.shop.single.SingleProductElement;
import dev.matswuuu.beeswarm.shop.single.SingleShopMenu;
import dev.matswuuu.beeswarm.shop.single.TicketProductElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.message.PayloadListener;
import gg.cristalix.enginex.Enginex;
import lombok.val;

@Component
public class OpenTicketShopMenuPayloadListener
        implements PayloadListener<OpenTicketShopMenuPayload> {

    @Override
    public Class<OpenTicketShopMenuPayload> getObjectType() {
        return OpenTicketShopMenuPayload.class;
    }

    @Override
    public String getChannel() {
        return MessageChannel.TICKET_SHOP_OPEN;
    }

    @Override
    public void onMessageReceived(OpenTicketShopMenuPayload payload) {
        val shopName = payload.getShopName();
        val product = payload.getProduct();
        val start = payload.getStart();
        val step = payload.getStep();
        val playerHoney = payload.getPlayerHoney();
        val count = payload.getCount();

        val screen = Enginex.getCurrentScreen();
        SingleShopMenu menu;
        if (screen instanceof SingleShopMenu) {
            menu = (SingleShopMenu) screen;
        } else {
            menu = new SingleShopMenu(new TicketProductElement(shopName, product));
            menu.open();
        }

        menu.updateHoney(playerHoney);
        menu.<TicketProductElement>getElement().update(start, step, count, playerHoney);
    }

}
