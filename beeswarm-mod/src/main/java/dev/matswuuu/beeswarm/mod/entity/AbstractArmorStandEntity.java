package dev.matswuuu.beeswarm.mod.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.experimental.SuperBuilder;

@SuperBuilder(toBuilder = true)
public abstract class AbstractArmorStandEntity<T extends AbstractArmorStandEntity<T>> extends AbstractEntity<T, EntityArmorStand> {

    @Override
    protected int getEntityTypeId() {
        return EntityProvider.ARMOR_STAND;
    }

    @Override
    public ItemStack getTexture() {
        return entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
    }

    @Override
    public T setTexture(ItemStack texture) {
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
        return genericThis;
    }

    @Override
    public void create() {
        super.create();
        entity.setSmall(true);
        entity.setMarker(true);
        rescale();
    }

}
