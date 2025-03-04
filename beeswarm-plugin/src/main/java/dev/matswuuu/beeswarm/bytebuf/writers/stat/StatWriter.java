package dev.matswuuu.beeswarm.bytebuf.writers.stat;

import dev.matswuuu.beeswarm.user.data.CountableStat;
import dev.matswuuu.beeswarm.user.data.Stat;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class StatWriter implements ByteBufWriter<Stat> {

    @Override
    public void write(ByteBufWriteContext context, Stat source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName().toLowerCase())
                .writeFloat(source.getValue())
                .writeFloat(source.getDefaultValue())
                .writeBoolean(source instanceof CountableStat);

    }

}
