package dev.matswuuu.beeswarm.bytebuf.writers.item.inventory;

import dev.matswuuu.beeswarm.bytebuf.writers.item.AbstractItemWriter;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class InventoryItemWriter<T extends AbstractItem & InventoryItem>
        implements ByteBufWriter<T> {

    private static final int INDEX = 0;

    AbstractItemWriter abstractItemWriter;

    public <K extends AbstractItem & InventoryItem> void write(
            K source, AdvancedByteBuf byteBuf, int index) {
        abstractItemWriter.write(source, index, byteBuf);
        byteBuf.writeString(source.getCategory().name());
    }

    @Override
    public boolean match(Object source) {
        return source instanceof AbstractItem && source instanceof InventoryItem;
    }

    @Override
    public void write(ByteBufWriteContext context, T source,
                      AdvancedByteBuf byteBuf) {
        write(source, byteBuf, INDEX);
    }

}
