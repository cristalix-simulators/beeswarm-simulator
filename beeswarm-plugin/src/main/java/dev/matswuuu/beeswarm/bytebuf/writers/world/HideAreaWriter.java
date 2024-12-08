package dev.matswuuu.beeswarm.bytebuf.writers.world;

import dev.matswuuu.beeswarm.data.world.hidearea.HideArea;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class HideAreaWriter implements ByteBufWriter<HideArea> {

    @Override
    public void write(ByteBufWriteContext context, HideArea source, AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.worldName())
                .writeV3(source.pos1())
                .writeV3(source.pos2());
    }

}
