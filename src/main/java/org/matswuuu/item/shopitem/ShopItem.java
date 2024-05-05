package org.matswuuu.item.shopitem;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.user.Equipment;
import org.matswuuu.user.Stats;
import ru.cristalix.core.item.ItemModifier;

import java.util.LinkedList;
import java.util.Map;

import static org.matswuuu.user.Equipment.*;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class ShopItem extends AbstractItem {

    ItemStack itemStack;
    String shop;
    long price;
    Map<String, Integer> shopCost;
    Map<Stats, Double> stats;
    Equipment part;

    public ShopItem(String name, String localizedName, String description, String wordDescription,
                    String shop, long price, Map<String, Integer> shopCost, Map<Stats, Double> stats, Equipment part) {
        super(name, localizedName, description, wordDescription);
        this.shop = shop;
        this.price = price;
        this.shopCost = shopCost;
        this.stats = stats;
        this.part = part;

        val material = switch (part) {
            case HAT -> Material.LEATHER_HELMET;
            case BAG -> Material.LEATHER_CHESTPLATE;
            case BELT -> Material.LEATHER_LEGGINGS;
            case BOOTS -> Material.LEATHER_BOOTS;
            case TOOL -> Material.WOOD_SPADE;
            case SPRINKLER -> Material.STONE;
        };

        val lore = new LinkedList<String>();
        for (val s : stats.entrySet())
            lore.add(STR."§7\{s.getKey().getName()} §c\{s.getValue() * 100}%\n");

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.itemStack = ItemModifier.modifier(new ItemStack(material))
                .nbt(nbt)
                .name(localizedName)
                .lore(lore)
                .addFlags(ItemFlag.values())
                .get();
    }

}
