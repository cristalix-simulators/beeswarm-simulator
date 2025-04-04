package dev.matswuuu.beeswarm.structure.blender.bytebuf.writer;

import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.structure.blender.CraftingItem;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class CraftingItemWriter implements ByteBufWriter<CraftingItem> {

    DescriptionService descriptionService;

    @Override
    public void write(ByteBufWriteContext context,
                      CraftingItem source,
                      AdvancedByteBuf byteBuf) {
        val itemName = source.itemName();
        val craftTime = source.craftTime().toMillis();
        val ingredients = source.price();
        val characteristics = descriptionService.getListJsonDescription(itemName);

        byteBuf.writeString(itemName)
                .writeLong(craftTime)
                .writeMap(ingredients)
                .writeStringCollection(characteristics);
    }

}
