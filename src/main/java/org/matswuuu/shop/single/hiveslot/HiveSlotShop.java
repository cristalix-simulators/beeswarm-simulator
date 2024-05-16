package org.matswuuu.shop.single.hiveslot;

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
import org.matswuuu.shop.single.AbstractSingleShop;
import ru.cristalix.core.item.ItemModifier;

import java.util.HashMap;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class HiveSlotShop extends AbstractSingleShop {

    long[] prices;

    public HiveSlotShop(String name, String localizedName, Location location, ItemStack itemStack,
                        long[] prices) {
        super(name, localizedName, location, itemStack, 25);
        this.prices = prices;
        this.data.writeIntArray(new int[]{1}).writeMap(new HashMap<>());
    }

}
