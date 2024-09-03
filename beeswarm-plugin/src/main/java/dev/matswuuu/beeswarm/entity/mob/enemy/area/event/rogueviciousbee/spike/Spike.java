package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee.spike;

import dev.matswuuu.beeswarm.entity.token.EntityPublicToken;
import dev.matswuuu.beeswarm.entity.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Spike extends AbstractSpike {

    boolean alive;

    public Spike(Location location) {
        super(5, TimeUnit.SECONDS);
        createEntity(location.clone().add(0.5, 0, 0.5));
        spawnEntity(location);
    }

    public int getEntityId() {
        return entity.id;
    }

    public void appear() {
        alive = true;
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
    }

}
