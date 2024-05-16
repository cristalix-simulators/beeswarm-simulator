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
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.core.item.ItemModifier;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractSingleShop extends AbstractShop {

    Location location;
    ItemStack itemStack;
    AdvancedModTransfer data;

    public AbstractSingleShop(String name, String localizedName, Location location,
                              ItemStack itemStack, int beesRequired) {
        super(name, localizedName, beesRequired);
        this.location = location;
        this.itemStack = itemStack;
        this.data = new AdvancedModTransfer()
                .writeString(localizedName)
                .writeItem(itemStack);
    }

}
