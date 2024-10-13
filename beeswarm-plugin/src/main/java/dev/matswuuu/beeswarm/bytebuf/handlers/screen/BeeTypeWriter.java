package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.attribute.description.DescriptionService;
import dev.matswuuu.beeswarm.hive.bee.BeeType;
import dev.matswuuu.beeswarm.utils.ItemUtil;
import dev.matswuuu.beeswarm.utils.Utils;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.context.ByteBufWriteContext;
import dev.matswuuu.sprukkit.library.modtransfer.bytebuf.handler.ByteBufWriter;
import dev.matswuuu.sprukkit.library.util.PlayerUtil;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.ProfileUtil;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = {@Lazy, @Autowired})
public class BeeTypeWriter implements ByteBufWriter<BeeType> {

    DescriptionService descriptionService;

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
                .writeStringCollection(ItemUtil.getCharacteristics(source.getGiftedBonus(), true));

        var abilities = source.getAbilities();
        byteBuf.writeInt(abilities.size());
        for (var ability : abilities)
            byteBuf.writeString(ability)
                    .writeString(descriptionService.getI18nDescription(ability))
                    .writeBoolean(false);
    }

}
