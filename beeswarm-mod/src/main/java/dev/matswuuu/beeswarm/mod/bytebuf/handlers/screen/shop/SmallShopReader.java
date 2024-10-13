package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen.shop;

import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShop;
import dev.matswuuu.beeswarm.mod.screen.shop.small.SmallShopItemElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

public class SmallShopReader implements ByteBufReader<SmallShop> {

    @Override
    public Class<?> getType() {
        return SmallShop.class;
    }

    @Override
    public SmallShop read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shopName = source.readString();
        val item = SmallShopItemElement.builder()
                .name(source.readString())
                .localizedName(source.readString())
                .honeyPrice(source.readLong())
                .itemPrice(source.readMap(String.class, Long.class))
                .limitReached(source.readBoolean())
                .amounts(source.readLongList())
                .basicAmount(source.readLong())
                .build();
        item.setCanEquip(source.readBoolean());

        return new SmallShop(shopName, item);
    }

}
