package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.container.EffectContainer;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

@Component
public class EffectWriter implements ByteBufWriter<EffectContainer> {

    @Override
    public void write(ByteBufWriteContext context, EffectContainer source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getTexture())
                .writeString(source.getLocalizedName())
                .writeInt(1)
                .writeLong(source.getStart())
                .writeDouble(source.getDuration())
                .writeStringCollection(ItemUtil.getCharacteristics(source.getBuffs(), true));
    }

}
