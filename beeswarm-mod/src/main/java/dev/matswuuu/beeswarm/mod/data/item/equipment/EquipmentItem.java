package dev.matswuuu.beeswarm.mod.data.item.equipment;

import dev.matswuuu.beeswarm.mod.data.item.AbstractItem;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EquipmentItem extends AbstractItem {

    Equipment equipment;

    @Override
    public String getDescription() {
        return "";
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    @RequiredArgsConstructor
    public enum Equipment {
        HAT(EntityEquipmentSlot.HEAD),
        BAG(EntityEquipmentSlot.CHEST),
        BELT(EntityEquipmentSlot.LEGS),
        BOOTS(EntityEquipmentSlot.FEET),
        TOOL(EntityEquipmentSlot.MAINHAND),
        SPRINKLER(null);

        EntityEquipmentSlot slot;
    }

}
