package dev.matswuuu.beeswarm.mod.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.inventory.ItemTooltip;
import dev.matswuuu.beeswarm.util.TimeUtil;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.item.Items;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;

import java.util.List;
import java.util.Map;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet implements Equipable {

    private static final String DATE_FORMAT = "yyyy-MM-dd hh:mm:ss";

    String type;
    String name;
    long receivedTime;
    List<Stat> stats;
    int level;

    @Setter
    @NonFinal
    Map<String, Long> upgradeItems;

    @NonFinal
    int index;

    @Override
    public String getKey() {
        return String.valueOf(index);
    }

    @Override
    public ItemStack getItemStack() {
        return ItemBuilder.builder(Items.CLAY_BALL)
                .tagInfo("beeswarm", name)
                .get();
    }

    @Override
    public ItemTooltip getTooltip() {
        val description = I18n.of(I18N.BEESWARM_ELEMENT_TOOLTIP_AMULET_TIME_RECEIVED,
                TimeUtil.getMoscowTime(receivedTime));
        return new ItemTooltip(getLocalizedName(), stats, description);
    }

    public String getLocalizedName() {
        val formatted = String.format(I18NPattern.AMULET_LEVEL_LOCALIZED_NAME, name);
        return I18n.of(formatted, level);
    }

}
