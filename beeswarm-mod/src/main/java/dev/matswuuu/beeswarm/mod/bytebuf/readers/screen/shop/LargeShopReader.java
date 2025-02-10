package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.shop;

import dev.matswuuu.beeswarm.mod.screen.shop.large.LargeShop;
import dev.matswuuu.beeswarm.mod.screen.shop.large.PreviewShopItemElement;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.ArrayList;

@Component
public class LargeShopReader implements ByteBufReader<LargeShop> {

    @Override
    public Class<?> getType() {
        return LargeShop.class;
    }

    @Override
    public LargeShop read(ByteBufReadContext context, AdvancedByteBuf source) {
        val shopName = source.readString();
        val items = new ArrayList<PreviewShopItemElement>();

        while (source.isReadable())
            items.add(new PreviewShopItemElement(
                    source.readString(),
                    source.readString()
            ));

        return new LargeShop(shopName, items);
    }

}
