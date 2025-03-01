package dev.matswuuu.beeswarm.bytebuf.writers.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Lazy)
public class AbstractItemWriter {

    DescriptionService descriptionService;

    public void write(AbstractItem source, int index, AdvancedByteBuf byteBuf) {
        var itemName = source.getName();
        byteBuf.writeInt(index)
                .writeString(itemName)
                .writeStringCollection(descriptionService.getListDescription(itemName))
                .writeLong(source.getAmount());
    }

}
