package org.matswuuu.bee;

import dev.xdark.clientapi.entity.*;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.item.Item;
import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.world.World;
import lombok.Getter;
import lombok.Setter;
import ru.cristalix.enginex.Enginex;

import java.lang.reflect.Array;
import java.util.List;
import java.util.Random;
import java.util.UUID;

@Getter
public class Bee {
    private static final EntityPlayerSP client = Enginex.getPlayer();

    private final UUID uuid;
    private final EntityArmorStand entity;

    @Setter
    private ItemStack texture;
    @Setter
    private double animationStep = 0;

    public Bee(UUID uuid, ItemStack texture) {
        this.uuid = uuid;
        this.texture = texture;

        EntityProvider ep = Enginex.getClientApi().entityProvider();
        World world = Enginex.getWorld();
// todo: find entity by UUID
        world.getLoadedEntityList()

        entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setUniqueId(uuid);
        entity.setInvisible(false);
        entity.setMarker(true);
        entity.setSmall(true);
        entity.setInvisible(true);
        entity.setSize(0.1f, 0.1f);
        entity.teleport(0, 110, 0);

        entity.setItemInSlot(EntityEquipmentSlot.HEAD, ItemStack.of(Item.of(1), 1, 1));

        world.spawnEntity(entity);
    }
}
