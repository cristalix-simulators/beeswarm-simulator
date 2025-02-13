package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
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
                .writeString(source.color().getName())
                .writeString(source.rarity().getName())
                .writeInt(source.damage())
                .writeInt(source.gatherAmount())
                .writeInt(source.productionAmount())
                .writeStringCollection(statService.getCharacteristics(source.giftedBonus(), true));

        var abilities = source.abilities();
        byteBuf.writeInt(abilities.size());
        for (var ability : abilities.keySet()) {
            byteBuf.writeString(ability)
                    .writeString(descriptionService.getDescription(ability))
                    .writeBoolean(false);
        }
    }

}
