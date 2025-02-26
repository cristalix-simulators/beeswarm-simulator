package dev.matswuuu.beeswarm.mod.bytebuf.readers.inventory;

import dev.matswuuu.beeswarm.mod.data.item.InventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.RepeatableInventoryItem;
import dev.matswuuu.beeswarm.mod.data.item.UsableInventoryItem;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class InventoryItemReader implements ByteBufReader<InventoryItem> {

    @Override
    public Class<?> getType() {
        return InventoryItem.class;
    }

    @Override
    public InventoryItem read(ByteBufReadContext context, AdvancedByteBuf source) {
        val name = source.readString();
        val localizedName = source.readString();
        val description = source.readString();
        val characteristics = source.readStringList();
        val category = InventoryItem.Category.valueOf(source.readString());
        val usable = source.readBoolean();
        val repeatable = source.readBoolean();
        val amount = source.readLong();

        InventoryItem.InventoryItemBuilder<?, ?> builder;
        if (repeatable) builder = RepeatableInventoryItem.builder();
        else if (usable) builder = UsableInventoryItem.builder();
        else builder = InventoryItem.builder();

        return builder.name(name)
                .localizedName(localizedName)
                .description(description)
                .characteristics(characteristics)
                .category(category)
                .amount(amount)
                .build();
    }

}
