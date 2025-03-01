package dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.usable;

import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.UsableItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.experimental.UtilityClass;

@UtilityClass
public class RepeatableItemReader {

    public final int INDEX = 2;

    public AbstractItem.AbstractItemBuilder<?, ?> read(RepeatableItem.RepeatableItemBuilder<?, ?> builder,
                                                       AdvancedByteBuf byteBuf) {
        return InventoryItemReader.read(builder, byteBuf);
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(AdvancedByteBuf byteBuf) {
        return read(RepeatableItem.builder(), byteBuf);
    }

}
