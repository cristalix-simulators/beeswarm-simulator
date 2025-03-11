package dev.matswuuu.beeswarm.mod.data.entity.amulet;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.data.stat.Stat;
import dev.matswuuu.beeswarm.mod.entity.AbstractArmorStandEntity;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.experimental.SuperBuilder;
import lombok.val;

import java.util.List;
import java.util.stream.Collectors;

@SuperBuilder
@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Amulet extends AbstractArmorStandEntity<Amulet> implements Equipable {

    String type;
    String name;
    List<Stat> stats;

    @NonFinal
    int index;

    @Override
    public String getKey() {
        return String.valueOf(index);
    }

    @Override
    public ItemStack getItemStack() {
        return texture;
    }

    @Override
    public ItemTooltip getTooltip() {
        return new ItemTooltip(name, stats, "");
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

}
