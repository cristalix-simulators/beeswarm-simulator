package dev.matswuuu.beeswarm.mod.data.amulet;

import dev.matswuuu.beeswarm.I18NPattern;
import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.matswuuu.sprukkit.mod.util.ItemBuilder;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Collections;
import java.util.List;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Amulet implements Equipable {

    String type;
    String name;
    int index;
    List<String> characteristics;

    @Override
    public String getKey() {
        return String.valueOf(index);
    }

    @Override
    public ItemStack getItemStack() {
        return ItemBuilder.builder(Item.of(337))
                .tagInfo("beeswarm", name)
                .get();
    }

    @Override
    public ItemTooltip getTooltip() {
        return new ItemTooltip(getLocalizedName(), characteristics, "");
    }

    public String getLocalizedName() {
        return String.format(I18NPattern.ITEM_LOCALIZED_NAME_PATTERN, name);
    }

}
