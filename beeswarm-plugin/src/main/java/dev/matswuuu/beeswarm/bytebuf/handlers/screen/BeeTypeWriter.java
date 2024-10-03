package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class BeeTypeWriter implements ByteBufWriter<BeeType> {

    @Override
    public void write(ByteBufWriteContext context, BeeType source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName())
                .writeString(source.getColor().getName())
                .writeString(source.getRarity().getName())
                .writeInt(source.getDamage())
                .writeInt(source.getGatherAmount())
                .writeInt(source.getProductionAmount())
                .writeStringCollection(ItemUtil.getCharacteristics(source.getGiftedBonus(), true));
        for (var ability : source.getAbilities())
            byteBuf.writeString(ability)
                    .writeBoolean(false); // not done yet
    }

}
