package dev.matswuuu.beeswarm.bytebuf.handlers.screen.shop;

import dev.matswuuu.beeswarm.screen.shop.large.LargeShop;
import dev.matswuuu.beeswarm.screen.shop.large.PreviewShopItemElement;
import dev.matswuuu.beeswarm.screen.shop.small.SmallShop;
import dev.matswuuu.beeswarm.screen.shop.small.SmallShopItemElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.ArrayList;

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
                .build();
        item.setCanEquip(source.readBoolean());

        return new SmallShop(shopName, item);
    }

}
