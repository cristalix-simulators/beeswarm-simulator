package dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.usable;

import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.UsableItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class UsableItemReader {

    public final int INDEX = 1;

    public AbstractItem.AbstractItemBuilder<?, ?> read(UsableItem.UsableItemBuilder<?, ?> builder,
                                                       AdvancedByteBuf byteBuf) {
        return InventoryItemReader.read(builder, byteBuf);
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(AdvancedByteBuf byteBuf) {
        return read(UsableItem.builder(), byteBuf);
    }

}
