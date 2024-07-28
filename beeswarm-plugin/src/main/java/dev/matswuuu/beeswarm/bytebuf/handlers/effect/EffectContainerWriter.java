package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.Effect;
import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.sprukkit.library.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class EffectContainerWriter implements ByteBufWriter<EffectContainer> {

    @Override
    public void write(ByteBufWriteContext context, EffectContainer source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeStringCollection(source.getTextures())
                .writeInt(source.getAmount())
                .writeLong(source.getStart())
                .writeLong(source.getEnd());
    }

}
