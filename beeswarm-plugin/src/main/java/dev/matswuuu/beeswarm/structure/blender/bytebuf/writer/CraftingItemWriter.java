package dev.matswuuu.beeswarm.structure.blender.bytebuf.writer;

import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.structure.blender.CraftingItem;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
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
        var itemName = source.itemName();
        var craftTime = source.craftTime().toMillis();
        var ingredients = source.ingredients();
        var characteristics = descriptionService.getListJsonDescription(itemName);

        byteBuf.writeString(itemName)
                .writeLong(craftTime)
                .writeMap(ingredients)
                .writeStringCollection(characteristics);
    }

}
