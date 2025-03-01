package dev.matswuuu.beeswarm.mod.bytebuf.readers.item.equipment;

import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.equipment.EquipmentItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class EquipmentItemReader {

    public final int INDEX = 3;

    public AbstractItem.AbstractItemBuilder<?, ?> read(EquipmentItem.EquipmentItemBuilder<?, ?> builder,
                                                       AdvancedByteBuf byteBuf) {
        val equipment = EquipmentItem.Equipment.valueOf(byteBuf.readString());
        builder.equipment(equipment);
        return builder;
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(AdvancedByteBuf byteBuf) {
        return read(EquipmentItem.builder(), byteBuf);
    }

}
