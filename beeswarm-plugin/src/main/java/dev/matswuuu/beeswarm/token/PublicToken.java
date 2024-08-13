package dev.matswuuu.beeswarm.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EntityArmorStand;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftArmorStand;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED)
public abstract class PublicToken extends AbstractToken {

    ArmorStand entity;
    double y;

    double animationStep;

    public PublicToken(String name, long expireAfter, TimeUnit unit) {
        super(name, expireAfter, unit);
    }

    public void create(Location location) {
        this.location = location;
        y = location.getY() - 2;

        var craftWorld = ((CraftWorld) location.getWorld());
        var entityArmorStand = new EntityArmorStand(craftWorld.getHandle(),
                location.getX(), y, location.getZ());
        entity = new CraftArmorStand((CraftServer) Bukkit.getServer(), entityArmorStand);
        entityArmorStand.setEquipment(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
        entity.setHelmet(itemTexture);
//        entity.setVisible(false);
        entity.setGravity(false);
        entity.setAI(false);
        entity.setCanMove(false);
        entity.setCanPickupItems(false);
        entity.setCollidable(false);

        craftWorld.world.addEntity(entityArmorStand, CreatureSpawnEvent.SpawnReason.CUSTOM);
    }

    public void remove() {
        entity.remove();
    }

    public void rotate() {
        var loc = entity.getLocation();
        loc.setYaw(loc.getYaw() + 5);
        loc.setY(y + Math.sin(animationStep / 3) * 0.2);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
        else animationStep += 0.1;

        entity.teleport(loc);
    }

}
