package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.shop;

import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SingleItemElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class SmallShopReader implements ByteBufReader<SmallShop> {

    @Override
    public Class<?> getType() {
        return SmallShop.class;
    }

    @Override
    public SmallShop read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shopName = source.readString();

        val itemName = source.readString();
        val honeyPrice = source.readLong();
        val itemPrice = source.readMap(String.class, Long.class);
        val limitReacted = source.readBoolean();
        val disposable = source.readBoolean();
        val basicAmount = source.readLong();
        val canEquip = source.readBoolean();

        val item = new SingleItemElement();
        item.setDisposable(disposable)
                .setName(itemName)
                .setHoneyPrice(honeyPrice)
                .setItemPrice(itemPrice)
                .setLimitReached(limitReacted)
                .setBasicAmount(basicAmount)
                .setCanEquip(canEquip);
        item.init();

        return new SmallShop(shopName, item);
    }

}
