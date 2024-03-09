package org.matswuuu.item.shopitem.tool;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Stats;
import ru.cristalix.core.item.ItemModifier;


import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends ShopItem {
    int patches;
    int pollen;
    String pattern;
    double cooldown;

    ItemStack itemStack;

    public Tool(String name, String localizedName, String description, String wordDescription,
                String shop, long price, int[] loc, Map<String, Integer> shopCost,
                Map<Stats, Double> stats, int patches, int pollen, String pattern, double cooldown) {
        super(name, localizedName, description, wordDescription, shop, price, loc, shopCost, stats);
        this.patches = patches;
        this.pollen = pollen;
        this.pattern = pattern;
        this.cooldown = cooldown;

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);
        itemStack = ItemModifier
                .modifier(new ItemStack(Material.WOOD_SPADE))
                .nbt(nbt)
                .get();
    }
}
