package dev.matswuuu.beeswarm.mod.bytebuf.readers.bee;

import dev.matswuuu.beeswarm.mod.screen.glossary.page.bee.BeeData;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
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
        val rarity = BeeRarity.values()[data.readInt()];
        val color = data.readString();
        val damage = data.readInt();
        val gather = data.readInt();
        val production = data.readInt();
        val giftedBonus = context.readCollection(data, Stat.class);
        val abilities = data.readCollection(new ArrayList<>(), __ -> {
            val abilityName = data.readString();
            val abilityDescription = data.readString();
            val gifted = data.readBoolean();
            return new BeeData.BeeAbilityData(abilityName, abilityDescription, gifted);
        });

        return BeeData.builder()
                .name(name)
                .rarity(rarity)
                .color(color)
                .damage(damage)
                .gatherAmount(gather)
                .productionAmount(production)
                .giftedBonus(giftedBonus)
                .abilities(abilities)
                .build();
    }

}
