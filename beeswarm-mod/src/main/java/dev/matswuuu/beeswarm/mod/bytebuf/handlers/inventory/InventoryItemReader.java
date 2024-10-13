package dev.matswuuu.beeswarm.mod.bytebuf.handlers.inventory;

import dev.matswuuu.beeswarm.mod.item.InventoryItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;

public class InventoryItemReader implements ByteBufReader<InventoryItem> {

    @Override
    public Class<?> getType() {
        return InventoryItem.class;
    }

    @Override
    public InventoryItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        return new InventoryItem(
                source.readString(),
                source.readString(),
                source.readString(),
                source.readString(),
                source.readStringList(),
                source.readString(),
                source.readBoolean(),
                source.readBoolean(),
                source.readLong()
        );
    }

}
