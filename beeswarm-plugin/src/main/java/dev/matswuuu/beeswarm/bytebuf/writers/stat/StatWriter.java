package dev.matswuuu.beeswarm.bytebuf.writers.stat;

import dev.matswuuu.beeswarm.stat.data.Stat;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class StatWriter implements ByteBufWriter<Stat> {

    @Override
    public void write(ByteBufWriteContext context, Stat source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName())
                .writeFloat(source.getValue());

    }

}
