package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.description.DescriptionService;
import dev.matswuuu.beeswarm.stat.StatService;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.modtransfer.bytebuf.handler.ByteBufWriter;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class BeeTypeWriter implements ByteBufWriter<BeeType> {

    DescriptionService descriptionService;
    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, BeeType source,
                      AdvancedByteBuf byteBuf) {
        byteBuf.writeString(source.getName())
                .writeInt(source.getRarity().ordinal())
                .writeString(source.getColor().name())
                .writeInt(source.getDamage())
                .writeInt(source.getGatherAmount())
                .writeInt(source.getProductionAmount());

        var giftedBonus = source.getGiftedBonus();
        byteBuf.writeInt(giftedBonus.size());
        for (var e : giftedBonus.entrySet()) {
            var stat = statService.getStat(e.getKey(), e.getValue());
            context.write(byteBuf, stat);
        }

        var abilities = source.getAbilities();
        byteBuf.writeInt(abilities.size());
        for (var ability : abilities.keySet()) {
            byteBuf.writeString(ability)
                    .writeString(descriptionService.getJsonDescription(ability))
                    .writeBoolean(false);
        }
    }

}
