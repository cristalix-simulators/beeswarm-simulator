package dev.matswuuu.beeswarm.bytebuf.handlers.screen.shop;

import dev.matswuuu.beeswarm.screen.shop.large.LargeShop;
import dev.matswuuu.beeswarm.screen.shop.large.PreviewShopItemElement;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.ArrayList;

public class LargeShopReader implements ByteBufReader<LargeShop> {

    @Override
    public Class<?> getType() {
        return LargeShop.class;
    }

    @Override
    public LargeShop read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shopName = source.readString();
        val items = new ArrayList<PreviewShopItemElement>();

        while (source.isReadable()) {
            val item = PreviewShopItemElement.builder()
                    .name(source.readString())
                    .localizedName(source.readString())
                    .honeyPrice(source.readLong())
                    .build();
            items.add(item);
        }

        return new LargeShop(shopName, items);
    }

}
