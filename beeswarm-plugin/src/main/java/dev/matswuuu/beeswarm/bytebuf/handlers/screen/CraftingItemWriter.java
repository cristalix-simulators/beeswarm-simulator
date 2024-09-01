package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.structure.blender.CraftingItem;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class CraftingItemWriter implements ByteBufWriter<CraftingItem> {

    @Override
    public void write(ByteBufWriteContext context, CraftingItem source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.name())
                .writeStringCollection(source.characteristics())
                .writeMap(source.price());
    }

}
