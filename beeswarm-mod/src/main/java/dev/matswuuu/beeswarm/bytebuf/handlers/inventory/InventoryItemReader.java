package dev.matswuuu.beeswarm.bytebuf.handlers.inventory;

import dev.matswuuu.beeswarm.screen.inventory.InventoryItem;
import dev.matswuuu.beeswarm.screen.inventory.InventoryManager;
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
                source.readInt(),
                source.readString(),
                source.readString(),
                source.readString(),
                source.readString(),
                source.readStringList(),
                InventoryItem.Type.getType(source.readString()),
                source.readBoolean(),
                source.readBoolean(),
                source.readInt(),
                false
        );
    }

}
