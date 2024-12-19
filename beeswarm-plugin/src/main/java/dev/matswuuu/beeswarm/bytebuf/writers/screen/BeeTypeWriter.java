package dev.matswuuu.beeswarm.bytebuf.writers.screen;

import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.service.description.DescriptionServiceDispatcher;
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

    DescriptionServiceDispatcher descriptionServiceDispatcher;
    StatService statService;

    @Override
    public void write(ByteBufWriteContext context, BeeType source,
                      AdvancedByteBuf byteBuf) {
        var name = source.getName();
        byteBuf.writeString(name)
                .writeString(source.getColor().getName())
                .writeString(source.getRarity().getName())
                .writeInt(source.getDamage())
                .writeInt(source.getGatherAmount())
                .writeInt(source.getProductionAmount())
                .writeStringCollection(statService.getCharacteristics(source.getGiftedBonus(), true));

        var abilities = source.getAbilities();
        byteBuf.writeInt(abilities.size());
        for (var ability : abilities)
            byteBuf.writeString(ability)
                    .writeString(descriptionServiceDispatcher.getDescription(ability))
                    .writeBoolean(false);
    }

}
