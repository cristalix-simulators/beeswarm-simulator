package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.EffectContainer;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectContainer;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class FieldEffectContainerWriter implements ByteBufWriter<FieldEffectContainer> {

    @Override
    public void write(ByteBufWriteContext context, FieldEffectContainer source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeStringCollection(source.getTextures())
                .writeInt(source.getAmount())
                .writeLong(source.getStart())
                .writeLong(source.getEnd());
    }

}
