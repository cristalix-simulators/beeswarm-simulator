package dev.matswuuu.beeswarm.structure.blender.bytebuf.writer;

import dev.matswuuu.beeswarm.structure.blender.CraftingItem;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class CraftingItemWriter implements ByteBufWriter<CraftingItem> {

    @Override
    public void write(ByteBufWriteContext context,
                      CraftingItem source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.itemName())
                .writeLong(source.craftTime().toMillis())
                .writeMap(source.price());
    }

}
