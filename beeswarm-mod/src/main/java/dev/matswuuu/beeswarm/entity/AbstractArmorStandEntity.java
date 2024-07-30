package dev.matswuuu.beeswarm.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;

import java.util.UUID;

public abstract class AbstractArmorStandEntity<T extends AbstractEntity<T, EntityArmorStand>> extends AbstractEntity<T, EntityArmorStand> {

    public AbstractArmorStandEntity(UUID uuid) {
        super(uuid);
    }

    public AbstractArmorStandEntity() {
        super();
    }

    @Override
    protected int getEntityId() {
        return EntityProvider.ARMOR_STAND;
    }

    @Override
    public ItemStack getTexture() {
        return entity.getItemStackFromSlot(EntityEquipmentSlot.HEAD);
    }

    @Override
    public T setTexture(ItemStack texture) {
        this.texture = texture;
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
        return genericThis;
    }

    @Override
    public void create() {
        super.create();
        entity.setSmall(true);
        rescale();
    }

}
