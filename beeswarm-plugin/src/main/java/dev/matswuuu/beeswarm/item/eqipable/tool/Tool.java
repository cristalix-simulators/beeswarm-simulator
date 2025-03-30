package dev.matswuuu.beeswarm.item.eqipable.tool;

import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.EquipableItem;
import dev.matswuuu.beeswarm.user.data.Equipment;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.extern.jackson.Jacksonized;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;

import java.time.Duration;
import java.util.Map;

@Jacksonized
@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends EquipableItem {

    String pattern;
    Duration cooldown;

    public ItemStack getItemStack() {
        var itemStack = Utils.getTexturedItemStack(name);
        itemStack.setUnbreakable(true);
        itemStack.setType(Equipment.TOOL.getMaterial());
        itemStack.addItemFlags(ItemFlag.values());
        return itemStack;
    }

    @Override
    public Equipment getPart() {
        return Equipment.TOOL;
    }

}
