package org.matswuuu.shop.single;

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
import org.matswuuu.structures.Structure;
import org.matswuuu.utils.Utils;
import ru.cristalix.core.i18n.I18n;
import ru.cristalix.core.item.ItemModifier;

import java.util.LinkedList;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static net.minecraft.server.v1_12_R1.StatisticList.stats;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class SingleShop extends AbstractShop {

    Location location;
    AbstractItem item;
    int[] amounts;
    long honeyCost;
    Map<String, Integer> itemCost;
    ItemStack itemStack;

    public SingleShop(String name, String localizedName, Location location, AbstractItem item,
                      int[] amounts, long honeyCost, Map<String, Integer> itemCost) {
        super(name, localizedName);
        this.location = location;
        this.item = item;
        this.amounts = amounts;
        this.honeyCost = honeyCost;
        this.itemCost = itemCost;

        val nbt = new NBTTagCompound();
        nbt.setString("beeswarm", name);

        this.itemStack = ItemModifier.modifier(new ItemStack(Material.STONE))
                .nbt(nbt)
                .name(item.getLocalizedName())
                .addFlags(ItemFlag.values())
                .get();
    }

}
