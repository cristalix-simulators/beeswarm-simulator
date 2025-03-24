package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.shop;

import dev.matswuuu.beeswarm.item.ItemName;
import dev.matswuuu.beeswarm.mod.screen.shop.configuration.ClientTicketShop;
import dev.matswuuu.beeswarm.mod.screen.shop.element.single.TicketProductElement;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SingleItemElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.HashMap;

@Component
public class TicketShopReader implements ByteBufReader<ClientTicketShop> {

    @Override
    public Class<?> getType() {
        return ClientTicketShop.class;
    }

    @Override
    public ClientTicketShop read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shopName = source.readString();
        val start = source.readLong();
        val step = source.readLong();
        val purchased = source.readLong();

        val item = new TicketProductElement();
        val shop = new ClientTicketShop(shopName, item, start, step);
        shop.setPurchased(purchased);
        item.setShop(shop)
                .setDisposable(false)
                .setName(ItemName.TICKET)
                .setItemPrice(new HashMap<>())
                .setLimitReached(false)
                .setBasicAmount(1)
                .setCanEquip(false);
        item.init();

        return shop;
    }

}
