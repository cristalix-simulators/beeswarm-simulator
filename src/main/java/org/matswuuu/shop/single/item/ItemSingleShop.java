package org.matswuuu.shop.single.item;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.shop.AbstractShop;
import org.matswuuu.shop.single.AbstractSingleShop;
import ru.cristalix.core.item.ItemModifier;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ItemSingleShop extends AbstractSingleShop {

    AbstractItem item;
    int[] amounts;
    long honeyCost;
    Map<String, Integer> itemCost;

    public ItemSingleShop(String name, String localizedName, Location location, ItemStack itemStack,
                          int beesRequired, AbstractItem item, int[] amounts, long honeyCost,
                          Map<String, Integer> itemCost) {
        super(name, localizedName, location, itemStack, beesRequired);
        this.item = item;
        this.amounts = amounts;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;
        this.data.writeIntArray(amounts).writeMap(itemCost);
    }
}
