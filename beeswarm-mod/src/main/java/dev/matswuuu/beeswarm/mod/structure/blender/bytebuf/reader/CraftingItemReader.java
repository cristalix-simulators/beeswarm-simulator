package dev.matswuuu.beeswarm.mod.structure.blender.bytebuf.reader;

import dev.matswuuu.beeswarm.mod.structure.blender.data.CraftingItemData;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

@Component
public class CraftingItemReader implements ByteBufReader<CraftingItemData> {

    @Override
    public Class<?> getType() {
        return CraftingItemData.class;
    }

    @Override
    public CraftingItemData read(ByteBufReadContext context, AdvancedByteBuf source) {
        val itemName = source.readString();
        val craftingTime = source.readLong();
        val ingredients = source.readMap(String.class, long.class);
        val characteristics = source.readStringList();

        return CraftingItemData.builder()
                .itemName(itemName)
                .craftingTime(craftingTime)
                .ingredients(ingredients)
                .characteristics(characteristics)
                .build();
    }

}
