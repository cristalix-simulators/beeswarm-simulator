package dev.matswuuu.beeswarm.mod.bytebuf.readers.item.equipment;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.data.item.equipment.EquipmentItem;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.experimental.UtilityClass;
import lombok.val;

@UtilityClass
public class EquipmentItemReader {

    public final int INDEX = 3;

    private static String getKey(String part) {
        switch (part) {
            case "HAT":
                return EntityEquipmentSlot.HEAD.getName();
            case "BAG":
                return EntityEquipmentSlot.CHEST.getName();
            case "BELT":
                return EntityEquipmentSlot.LEGS.getName();
            case "BOOTS":
                return EntityEquipmentSlot.FEET.getName();
            case "TOOL":
                return EntityEquipmentSlot.MAINHAND.getName();
            case "SPRINKLER":
                return "null";
        }

        throw new IllegalArgumentException("Unknown equipment part: " + part);
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(EquipmentItem.EquipmentItemBuilder<?, ?> builder,
                                                       AdvancedByteBuf byteBuf) {
        val part = byteBuf.readString();
        val itemId = byteBuf.readInt();
        val textureValue = byteBuf.readString();
        val itemStack = ItemBuilder.builder(Item.of(itemId))
                .tagInfo("beeswarm", textureValue)
                .get();
        builder.key(getKey(part))
                .itemStack(itemStack);
        return builder;
    }

    public AbstractItem.AbstractItemBuilder<?, ?> read(AdvancedByteBuf byteBuf) {
        return read(EquipmentItem.builder(), byteBuf);
    }

}
