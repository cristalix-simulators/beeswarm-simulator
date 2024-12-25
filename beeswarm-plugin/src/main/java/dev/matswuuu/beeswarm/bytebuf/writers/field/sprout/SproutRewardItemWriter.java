package dev.matswuuu.beeswarm.bytebuf.writers.field.sprout;

import dev.matswuuu.beeswarm.field.sprout.Sprout;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class SproutRewardItemWriter implements ByteBufWriter<Sprout.SproutRewardItem> {

    @Override
    public void write(ByteBufWriteContext context, Sprout.SproutRewardItem source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.itemName())
                .writeInt(source.min())
                .writeInt(source.max())
                .writeDouble(source.probability());
    }

}
