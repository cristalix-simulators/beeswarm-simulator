package org.matswuuu.entity;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class AbstractEntity {
    final UUID uuid;
    final double speed;

    ItemStack texture;
    float width;
    float height;
    EntityArmorStand entity;

    protected AbstractEntity(UUID uuid, double speed, ItemStack texture, float width, float height) {
        this.uuid = uuid;
        this.speed = speed;
        this.texture = texture;
        this.width = width;
        this.height = height;

        createEntity();
    }

    public void remove() {
        Enginex.getWorld().removeEntity(entity);
    }

    public void createEntity() {
        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
//        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);
        entity.setSize(width, height);

        Enginex.getWorld().spawnEntity(entity);
    }
}
