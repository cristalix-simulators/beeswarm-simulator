package dev.matswuuu.beeswarm.bytebuf.writers.item.equipment;

import dev.matswuuu.beeswarm.bytebuf.writers.item.AbstractItemWriter;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipmentItemWriter implements ByteBufWriter<AbstractShopItem> {

    private static final int INDEX = 3;

    AbstractItemWriter abstractItemWriter;

    @Override
    public boolean match(Object source) {
        return source instanceof AbstractShopItem;
    }

    @Override
    public void write(ByteBufWriteContext context, AbstractShopItem source,
                      AdvancedByteBuf byteBuf) {
        abstractItemWriter.write(source, INDEX, byteBuf);
        byteBuf.writeString(source.getPart().name())
                .writeInt(source.getItemId())
                .writeString(source.getTextureValue());
    }

}
