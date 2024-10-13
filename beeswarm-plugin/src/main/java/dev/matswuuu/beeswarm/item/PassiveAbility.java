package dev.matswuuu.beeswarm.item;

import dev.matswuuu.beeswarm.user.data.Stats;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

public interface PassiveAbility {

    String getName();

    String getLocalizedName();

    ItemStack getTexture();

    Map<Stats, Float> getBuffs();

}
