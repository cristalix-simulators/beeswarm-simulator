package dev.matswuuu.beeswarm.mod.data.equipment;

import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.xdark.clientapi.item.ItemStack;

public interface Equipable {

    String getKey();

    ItemStack getItemStack();

    ItemTooltip getTooltip();

}
