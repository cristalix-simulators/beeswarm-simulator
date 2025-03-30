package dev.matswuuu.beeswarm.item.eqipable.armor;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.util.Map;

@Jacksonized
@SuperBuilder
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ArmorItem extends EquipableItem {

    Equipment part;

    public ItemStack getItemStack() {
        var itemStack = Utils.getTexturedItemStack(name);
        itemStack.setUnbreakable(true);
        itemStack.setType(part.getMaterial());
        itemStack.addItemFlags(ItemFlag.values());
        return itemStack;
    }

    @Override
    public Equipment getPart() {
        return part;
    }

}
