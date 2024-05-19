package org.matswuuu.item;

import org.bukkit.inventory.ItemStack;
import org.matswuuu.user.Stats;

import java.util.Map;

public interface PassiveAbility {

    String name = null;
    String localizedName = null;
    ItemStack texture = null;
    Map<Stats, Double> buffs = null;

    default String getName() {
        return name;
    }

    default String getLocalizedName() {
        return localizedName;
    }

    default ItemStack getTexture() {
        return texture;
    }

    default Map<Stats, Double> getBuffs() {
        return buffs;
    }

}
