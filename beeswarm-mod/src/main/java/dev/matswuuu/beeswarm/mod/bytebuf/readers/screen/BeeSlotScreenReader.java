package dev.matswuuu.beeswarm.mod.bytebuf.readers.screen;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.screen.slot.BeeRarity;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreenManager;
import dev.matswuuu.beeswarm.mod.screen.slot.HiveSlotScreen;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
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
import ru.cristalix.i18n.I18n;

import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class BeeSlotScreenReader implements ByteBufReader<HiveSlotScreen> {

    @AutowiredBean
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

        val localizedColor = String.format(I18NPattern.BEE_COLOR_LOCALIZED_NAME_PATTERN, color.toLowerCase());
        val localizedRarity = String.format(I18NPattern.BEE_RARITY_LOCALIZED_NAME_PATTERN, rarity.toLowerCase());

        var i = 0;
        List<Rectangle> descriptionElements = CollectionUtils.listOf(
                hiveSlotScreenManager.createDescription(
                        I18N.BEESWARM_BEE_HIVE_COLOR, localizedColor, i++),
                hiveSlotScreenManager.createDescription(
                        I18N.BEESWARM_BEE_HIVE_RARITY, localizedRarity, i++),
                hiveSlotScreenManager.createDescription(
                        I18n.of(I18N.BEESWARM_BEE_HIVE_DAMAGE,
                                getPreviousAmount(level, damage, 0.05),
                                getAmount(level, damage, 0.05)
                        ), getPreviousAmount(level, damage, 0.05), i++),
                hiveSlotScreenManager.createDescription(
                        I18n.of(I18N.BEESWARM_BEE_HIVE_GATHER_AMOUNT,
                                getPreviousAmount(level, gather, 0.1),
                                getAmount(level, gather, 0.1)
                        ), getPreviousAmount(level, gather, 0.1), i++),
                hiveSlotScreenManager.createDescription(
                        I18n.of(I18N.BEESWARM_BEE_HIVE_PRODUCTION_AMOUNT,
                                getPreviousAmount(level, production, 0.1),
                                getAmount(level, production, 0.1)
                        ), getPreviousAmount(level, production, 0.1), i++)
        );

        var giftednessDescription = hiveSlotScreenManager.createDescription(
                I18N.BEESWARM_BEE_HIVE_GIFTED, giftedness, i).setInteractive(true);

        descriptionElements.add(giftednessDescription);

        return new HiveSlotScreen(index, BeeRarity.valueOf(rarity), item,
                localizedName, level, bond, nextBond, descriptionElements);
    }

    private int getPreviousAmount(int level, int value, double percent) {
        return getAmount(Math.max(level - 1, 0), value, percent);
    }

    private int getAmount(int level, int value, double percent) {
        return (int) (value * (1 + percent * level));
    }

}
