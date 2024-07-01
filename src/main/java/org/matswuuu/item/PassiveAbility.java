package org.matswuuu.item;

import org.bukkit.inventory.ItemStack;
import org.matswuuu.user.data.Stats;

import java.util.Map;

public interface PassiveAbility {

    String getName();

    String getLocalizedName();

    ItemStack getTexture();

    Map<Stats, Double> getBuffs();

}
