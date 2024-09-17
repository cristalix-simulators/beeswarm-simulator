package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.container.StackableEffectContainer;
import dev.matswuuu.beeswarm.utils.ItemUtil;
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
                .writeString(source.getLocalizedName())
                .writeInt(1)
                .writeLong(source.getStart())
                .writeDouble(source.getDuration())
                .writeStringCollection(ItemUtil.getCharacteristics(source.getBuffs(), true));
    }

}
