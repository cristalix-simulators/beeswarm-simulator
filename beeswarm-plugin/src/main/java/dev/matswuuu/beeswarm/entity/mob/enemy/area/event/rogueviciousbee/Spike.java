package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.entity.token.EntityPublicToken;
import dev.matswuuu.beeswarm.entity.token.PublicToken;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.EnumItemSlot;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Spike extends PublicToken<EntityPublicToken> {

    boolean alive;

    public Spike(Location location) {
        super("spike", 5, TimeUnit.SECONDS);
        createEntity(location);
        spawnEntity(location);
    }

    @Override
    public EntityPublicToken createEntity(Location spawnLocation) {
        super.createEntity(location.clone().add(0.5, 0, 0.5));
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(new ItemStack()));
        entity.setCanRotate(false);
        return entity;
    }

    public int getEntityId() {
        return entity.id;
    }

    public void appear() {
        alive = true;
        entity.setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(itemTexture));
    }

}
