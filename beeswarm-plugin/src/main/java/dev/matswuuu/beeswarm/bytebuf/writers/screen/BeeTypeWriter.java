package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.bee.configuration.BeeType;
import dev.matswuuu.beeswarm.service.description.DescriptionService;
import dev.matswuuu.beeswarm.service.stat.StatService;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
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
        byteBuf.writeString(source.name())
                .writeInt(source.rarity().ordinal())
                .writeString(source.color().name())
                .writeInt(source.damage())
                .writeInt(source.gatherAmount())
                .writeInt(source.productionAmount());

        var giftedBonus = source.giftedBonus();
        byteBuf.writeInt(giftedBonus.size());
        for (var e : giftedBonus.entrySet()) {
            var stat = statService.getStat(e.getKey(), e.getValue());
            context.write(byteBuf, stat);
        }

        var abilities = source.abilities();
        byteBuf.writeInt(abilities.size());
        for (var ability : abilities.keySet()) {
            byteBuf.writeString(ability)
                    .writeString(descriptionService.getJsonDescription(ability))
                    .writeBoolean(false);
        }
    }

}
