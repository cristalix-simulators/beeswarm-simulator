package dev.matswuuu.beeswarm.bytebuf.handlers.effect;

import dev.matswuuu.beeswarm.effect.container.FieldEffectContainer;
import dev.matswuuu.beeswarm.user.data.Stats;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Component
public class FieldEffectWriter implements ByteBufWriter<FieldEffectContainer> {

    @Override
    public void write(ByteBufWriteContext context, FieldEffectContainer source,
                      AdvancedByteBuf byteBuf) {
        var totalBuffs = new HashMap<Stats, Double>(){{
            putAll(source.getBuffs());
            putAll(source.getFieldBuffs());
        }};

        byteBuf.writeString(source.getTexture())
                .writeString(source.getLocalizedName())
                .writeLong(source.getStart())
                .writeDouble(source.getDuration())
                .writeStringCollection(ItemUtil.getCharacteristics(totalBuffs, true));
    }

}
