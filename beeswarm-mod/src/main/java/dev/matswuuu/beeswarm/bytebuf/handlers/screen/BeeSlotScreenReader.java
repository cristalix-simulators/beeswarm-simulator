package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.screen.slot.HiveSlotScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.val;

import java.util.Map;

public class BeeSlotScreenReader implements ByteBufReader<HiveSlotScreen> {

    @Override
    public Class<?> getType() {
        return HiveSlotScreen.class;
    }

    @Override
    public HiveSlotScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val rarity = BeeRarity.valueOf(source.readString());
        val item = source.readItem();
        val localizedName = source.readString();
        val damage = source.readInt();
        val gather = source.readInt();
        val production = source.readInt();
        val level = source.readInt();
        val bond = source.readLong();
        val nextBond = source.readLong();
        val gifted = source.readBoolean();

        Map<String, Object> description = CollectionUtils.linkedMapOf(
                "beeswarm.bee.damage", damage,
                "beeswarm.bee.productionamount", gather,
                "beeswarm.bee.gatheramount", production,
                "beeswarm.bee.gifted", (gifted ? "beeswarm.util.yes" : "beeswarm.util.no")
        );

        return new HiveSlotScreen(index, rarity, item, localizedName, level, bond, nextBond, description);
    }

}
