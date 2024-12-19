package dev.matswuuu.beeswarm.item;

import org.bukkit.inventory.ItemStack;

import java.util.Map;

public interface PassiveAbility {

    String getName();

    String getLocalizedName();

    ItemStack getTexture();

    Map<String, Float> getBuffs();

}
