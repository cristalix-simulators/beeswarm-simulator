package dev.matswuuu.beeswarm.bytebuf.writers.item.equipment;

import dev.matswuuu.beeswarm.bytebuf.writers.item.AbstractItemWriter;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EquipmentItemWriter implements ByteBufWriter<EquipableItem> {

    private static final int INDEX = 3;

    AbstractItemWriter abstractItemWriter;

    @Override
    public boolean match(Object source) {
        return source instanceof EquipableItem;
    }

    @Override
    public void write(ByteBufWriteContext context, EquipableItem source,
                      AdvancedByteBuf byteBuf) {
        abstractItemWriter.write(source, INDEX, byteBuf);
        byteBuf.writeString(source.getPart().name())
                .writeInt(source.getItemId())
                .writeString(source.getTextureValue());
    }

}
