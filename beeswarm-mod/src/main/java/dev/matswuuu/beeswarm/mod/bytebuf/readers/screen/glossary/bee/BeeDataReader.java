package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen.glossary.bee;

import dev.matswuuu.beeswarm.mod.BeeData;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class BeeDataReader implements ByteBufReader<BeeData> {

    @Override
    public Class<?> getType() {
        return BeeData.class;
    }

    @Override
    public BeeData read(ByteBufReadContext context, AdvancedByteBuf data) {
        val name = data.readString();
        val color = data.readString();
        val damage = data.readInt();
        val gather = data.readInt();
        val production = data.readInt();
        val giftedBonus = data.readStringList();
        val abilities = data.readCollection(new ArrayList<>(), __ -> {
           val abilityName = data.readString();
           val abilityDescription = data.readString();
           return new BeeData.BeeAbilityData(abilityName, abilityDescription);
        });

        return BeeData.builder()
                .name(name)
                .color(color)
                .damage(damage)
                .gatherAmount(gather)
                .productionAmount(production)
                .giftedBonus(giftedBonus)
                .abilities(abilities)
                .build();
    }

}
