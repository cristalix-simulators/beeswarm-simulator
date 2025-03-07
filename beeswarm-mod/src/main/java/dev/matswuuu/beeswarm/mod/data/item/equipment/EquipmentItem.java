package dev.matswuuu.beeswarm.mod.data.item.equipment;

import dev.matswuuu.beeswarm.mod.data.equipment.Equipable;
import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.matswuuu.beeswarm.mod.screen.inventory.ItemTooltip;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import lombok.val;

import java.util.Collections;
import java.util.List;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EquipmentItem extends AbstractItem implements Equipable {

    ItemStack itemStack;
    String key;

    @Override
    public ItemTooltip getTooltip() {
        return new ItemTooltip(getLocalizedName(), characteristics, getDescription());
    }

}
