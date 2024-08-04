package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.StackableEffect;
import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class StackableEffectWriter implements ByteBufWriter<StackableEffectContainer> {

    @Override
    public void write(ByteBufWriteContext context, StackableEffectContainer source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getTexture())
                .writeInt(source.getAmount())
                .writeLong(source.getStart())
                .writeLong(source.getEnd());
    }

}
