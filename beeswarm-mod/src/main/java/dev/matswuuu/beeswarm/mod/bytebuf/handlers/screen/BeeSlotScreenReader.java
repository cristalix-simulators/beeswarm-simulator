package dev.matswuuu.beeswarm.mod.bytebuf.handlers.screen;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.mod.screen.slot.GiftedBonusTooltip;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreenManager;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreen;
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
import ru.cristalix.i18n.I18n;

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
        val giftedness = source.readBoolean() ?
                I18N.BEESWARM_UTIL_YES_FIRST_CAPITAL_LETTER : I18N.BEESWARM_UTIL_NO_FIRST_CAPITAL_LETTER;
        val giftedBonus = source.readStringList();

        val localizedColor = "beeswarm.bee.color." + color.toLowerCase() + ".localized-name";
        val localizedRarity = "beeswarm.bee.rarity." + rarity.toLowerCase() + ".localized-name";

        var i = 0;
        List<Rectangle> descriptionElements = CollectionUtils.listOf(
                hiveSlotScreenManager.createDescription(
                        I18N.BEESWARM_BEE_HIVE_COLOR, localizedColor, i++),
                hiveSlotScreenManager.createDescription(
                        I18N.BEESWARM_BEE_HIVE_RARITY, localizedRarity, i++),
                hiveSlotScreenManager.createDescription(
                        I18N.BEESWARM_BEE_HIVE_DAMAGE, damage, i++),
                hiveSlotScreenManager.createDescription(
                        I18n.of(I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT,
                                gather, getAmount(level, gather)), gather, i++),
                hiveSlotScreenManager.createDescription(
                        I18n.of(I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT,
                                production, getAmount(level, production)), production, i++)
        );

        var giftednessDescription = hiveSlotScreenManager.createDescription(
                I18N.BEESWARM_BEE_HIVE_GIFTED, giftedness, i).setInteractive(true);
        val tooltip = new GiftedBonusTooltip(giftedBonus);
        giftednessDescription.registerEvent(PreRenderEvent.class, event -> {
            if (giftednessDescription.isHover()) tooltip.render();
        });

        descriptionElements.add(giftednessDescription);

        return new HiveSlotScreen(index, BeeRarity.valueOf(rarity), item,
                localizedName, level, bond, nextBond, descriptionElements);
    }

    private int getAmount(int level, int value) {
        return (int) (value * (1 + 0.1 * level));
    }

}
