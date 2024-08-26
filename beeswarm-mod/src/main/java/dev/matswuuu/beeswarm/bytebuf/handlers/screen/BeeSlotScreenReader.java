package dev.matswuuu.beeswarm.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.screen.slot.GiftedBonusTooltip;
import dev.matswuuu.beeswarm.screen.slot.HiveSlotScreenManager;
import dev.matswuuu.beeswarm.screen.slot.HiveSlotScreen;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.context.ByteBufReadContext;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.handler.ByteBufReader;
import dev.matswuuu.sprukkit.mod.util.CollectionUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.element.Rectangle;
import ru.cristalix.enginex.event.tick.PreRenderEvent;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSlotScreenReader implements ByteBufReader<HiveSlotScreen> {

    HiveSlotScreenManager hiveSlotScreenManager;

    @Override
    public Class<?> getType() {
        return HiveSlotScreen.class;
    }

    @Override
    public HiveSlotScreen read(ByteBufReadContext context, AdvancedByteBuf source) {
        val index = source.readInt();
        val rarity = source.readString();
        val item = source.readItem();
        val localizedName = source.readString();
        val damage = source.readInt();
        val color = source.readString();
        val gather = source.readInt();
        val production = source.readInt();
        val level = source.readInt();
        val bond = source.readLong();
        val nextBond = source.readLong();
        val giftedness = source.readBoolean() ? "beeswarm.util.yes" : "beeswarm.util.no";
        val giftedBonus = source.readStringList();

        val localizedColor = "beeswarm.bee.color." + color.toLowerCase() + ".localized-name";
        val localizedRarity = "beeswarm.bee.rarity." + rarity.toLowerCase() + ".localized-name";

        var i = 0;
        List<Rectangle> descriptionElements = CollectionUtils.listOf(
                hiveSlotScreenManager.createDescription("beeswarm.bee.color", localizedColor, i++),
                hiveSlotScreenManager.createDescription("beeswarm.bee.rarity", localizedRarity, i++),
                hiveSlotScreenManager.createDescription("beeswarm.bee.damage", damage, i++),
                hiveSlotScreenManager.createDescription("beeswarm.bee.gatheramount", gather, i++),
                hiveSlotScreenManager.createDescription("beeswarm.bee.productionamount", production, i++)
        );

        var giftednessDescription = hiveSlotScreenManager.createDescription("beeswarm.bee.gifted", giftedness, i)
                .setInteractive(true);
        val tooltip = new GiftedBonusTooltip(giftedBonus);
        giftednessDescription.registerEvent(PreRenderEvent.class, event -> {
            if (giftednessDescription.isHover()) tooltip.render();
        });

        descriptionElements.add(giftednessDescription);

        return new HiveSlotScreen(index, BeeRarity.valueOf(rarity), item,
                localizedName, level, bond, nextBond, descriptionElements);
    }



}
