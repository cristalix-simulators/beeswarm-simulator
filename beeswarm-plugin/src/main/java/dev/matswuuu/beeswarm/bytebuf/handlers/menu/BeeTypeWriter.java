package dev.matswuuu.beeswarm.bytebuf.handlers.menu;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufHandler;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.stream.Collectors;

@Component
public class BeeTypeWriter implements ByteBufWriter<BeeType> {

    @Override
    public void write(ByteBufWriteContext context, BeeType source,
                      AdvancedByteBuf byteBuf) {
        var giftedBonus = source.getGiftedBonus().entrySet().stream()
                .collect(Collectors.toMap(e -> e.getKey().getName(), Map.Entry::getValue));

        byteBuf.writeString(source.getName())
                .writeString(source.getLocalizedName())
                .writeString(source.getColor().getName())
                .writeString(source.getRarity().getName())
                .writeInt(source.getGatherAmount())
                .writeInt(source.getProductionAmount())
                .writeInt(source.getDamage())
                .writeStringCollection(source.getAbilities())
                .writeMap(giftedBonus);
    }

}
