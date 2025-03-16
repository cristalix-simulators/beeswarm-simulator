package dev.matswuuu.beeswarm.bytebuf.writers.item;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.base.NullItem;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.List;

@Order
@Component
public class NullItemWriter implements ByteBufWriter<NullItem> {

    private static final int INDEX = -1;

    @Override
    public boolean match(Object source) {
        return source instanceof NullItem;
    }

    @Override
    public void write(ByteBufWriteContext context, NullItem source,
                      AdvancedByteBuf byteBuf) {
        var itemName = source.getName();
        byteBuf.writeInt(INDEX)
                .writeString(itemName)
                .writeStringCollection(List.of())
                .writeLong(0);
    }

}
