package dev.matswuuu.beeswarm.entity.mob.enemy.ant.lawnmower;

import dev.matswuuu.beeswarm.entity.pathfinder.PathfinderGoalLawnmower;
import dev.matswuuu.sprukkit.util.WorldUtil;
import net.minecraft.server.v1_12_R1.EntityMonster;
import net.minecraft.server.v1_12_R1.GenericAttributes;
import net.minecraft.server.v1_12_R1.PathfinderGoalFloat;
import org.bukkit.Location;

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
