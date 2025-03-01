package dev.matswuuu.beeswarm.mod.bytebuf.readers.item;

import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.equipment.EquipmentItemReader;
import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.InventoryItemReader;
import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.usable.RepeatableItemReader;
import dev.matswuuu.beeswarm.mod.bytebuf.readers.item.inventory.usable.UsableItemReader;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.equipment.EquipmentItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.RepeatableItem;
import dev.matswuuu.beeswarm.mod.data.item.inventory.usable.UsableItem;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class ItemReader implements ByteBufReader<AbstractItem> {

    private static AbstractItem.AbstractItemBuilder<?, ?> getBuilder(int index, AdvancedByteBuf byteBuf) {
        switch (index) {
            // Inventory
            case InventoryItemReader.INDEX:
                return InventoryItemReader.read(byteBuf);
            case UsableItemReader.INDEX:
                return UsableItemReader.read(byteBuf);
            case RepeatableItemReader.INDEX:
                return RepeatableItemReader.read(byteBuf);

            case EquipmentItemReader.INDEX:
                return EquipmentItemReader.read(byteBuf);

            default: throw new IllegalArgumentException("Invalid index: " + index);
        }
    }

    @Override
    public Class<?> getType() {
        return AbstractItem.class;
    }

    @Override
    public AbstractItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val name = source.readString();
        val characteristics = source.readStringList();
        val amount = source.readLong();

        return getBuilder(index, source)
                .name(name)
                .characteristics(characteristics)
                .amount(amount)
                .build();
    }

}
