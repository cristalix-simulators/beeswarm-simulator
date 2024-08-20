package dev.matswuuu.beeswarm.mob.enemymob.area.event;

import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemymob.EntityEnemyMob;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.SuperBuilder;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftItem;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;

@SuperBuilder
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityEventMob extends EntityEnemyMob {

    BoundingBox area;

    public EntityEventMob(EnemyMob enemyMob, Location spawnLocation,
                          BoundingBox area) {
        super(enemyMob, spawnLocation);
        this.area = area;

        setSlot(EnumItemSlot.HEAD, CraftItemStack.asNMSCopy(enemyMob.getTexture()));
        goalSelector.a(5, new PathfinderGoalEventMob(this));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(3, new PathfinderGoalRandomStrollLand(this, 1));
        goalSelector.a(4, new PathfinderGoalRandomLookaround(this));
    }

}
