package dev.matswuuu.beeswarm.bytebuf.writers.field;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class FieldWriter implements ByteBufWriter<Field> {

    @Override
    public void write(ByteBufWriteContext context, Field source, AdvancedByteBuf byteBuf) {
        var bb = source.getBoundingBox();
        byteBuf.writeString(source.getName())
                .writeString(source.getWorld())
                .writeVector(bb.getMid().toVector())
                .writeInt((int) bb.getRadius());
    }

}
