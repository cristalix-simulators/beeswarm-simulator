package dev.matswuuu.beeswarm.mob.enemy.ant.lawnmower;

import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.PathfinderGoalRandomMovement;
import dev.matswuuu.sprukkit.library.util.WorldUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.inventory.ItemStack;

public class LawnmowerEntity extends EntityMonster {

    public LawnmowerEntity(Lawnmower lawnmower, Location spawnLocation) {
        super(WorldUtil.getNMSWorld(spawnLocation));

        a(lawnmower.getUuid()); // set unique id
        setSize(lawnmower.getWidth(), lawnmower.getHeight());
        setLocation(spawnLocation.getX(), spawnLocation.getY(), spawnLocation.getZ(), 0, 0);
        setInvulnerable(true);

        getAttributeInstance(GenericAttributes.MOVEMENT_SPEED).setValue(lawnmower.getSpeed());
        getAttributeInstance(GenericAttributes.FOLLOW_RANGE).setValue(Double.MAX_VALUE);

        goalSelector.a(1, new PathfinderGoalLawnmower(this, lawnmower.getTargetLocation()));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
    }

}
