package dev.matswuuu.beeswarm.bytebuf.handlers.menu;

import dev.matswuuu.beeswarm.hive.slot.screen.BeeSlotScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import lombok.val;

import java.util.LinkedHashMap;

public class BeeSlotScreenReader implements ByteBufReader<BeeSlotScreen> {

    @Override
    public Class<?> getType() {
        return BeeSlotScreen.class;
    }

    @Override
    public BeeSlotScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val rarity = source.readString();
        val item = source.readItem();
        val localizedName = source.readString();
        val damage = source.readInt();
        val gather = source.readInt();
        val production = source.readInt();
        val level = source.readInt();
        val bond = source.readLong();
        val nextBond = source.readLong();
        val gifted = source.readBoolean();

        val description = new LinkedHashMap<String, Object>(){{
            put("beeswarm.bee.damage", damage);
            put("beeswarm.bee.productionamount", gather);
            put("beeswarm.bee.gatheramount", production);
            put("beeswarm.bee.gifted", (gifted ? "beeswarm.util.yes" : "beeswarm.util.no"));
        }};

        return new BeeSlotScreen(index, rarity, item, localizedName, level, bond, nextBond, description);
    }

}
