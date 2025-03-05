package dev.matswuuu.beeswarm.bytebuf.writers.item.inventory.uasble;

import dev.matswuuu.beeswarm.bytebuf.writers.item.inventory.InventoryItemWriter;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class UsableItemWriter<T extends AbstractItem & UsableItem>
        implements ByteBufWriter<T> {

    private static final int INDEX = 1;

    InventoryItemWriter<?> inventoryItemWriter;

    @Override
    public boolean match(Object source) {
        return source instanceof AbstractItem && source instanceof UsableItem;
    }

    @Override
    public void write(ByteBufWriteContext context, T source,
                      AdvancedByteBuf byteBuf) {
        inventoryItemWriter.write(source, byteBuf, INDEX);
    }

}
