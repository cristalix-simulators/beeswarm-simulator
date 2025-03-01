package dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.UsableItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import io.netty.buffer.ByteBuf;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class InventoryItemReader {

    public final int INDEX = 0;

    public AbstractItem.AbstractItemBuilder<?, ?> read(InventoryItem.InventoryItemBuilder<?, ?> builder,
                                                       AdvancedByteBuf byteBuf) {
        val category = InventoryItem.Category.valueOf(byteBuf.readString());
        builder.category(category);
        return builder;
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(AdvancedByteBuf byteBuf) {
        return read(InventoryItem.builder(), byteBuf);
    }

}
