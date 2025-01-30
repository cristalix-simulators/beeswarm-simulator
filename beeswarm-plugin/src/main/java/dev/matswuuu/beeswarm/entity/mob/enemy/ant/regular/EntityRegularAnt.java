package dev.matswuuu.beeswarm.entity.mob.enemy.ant.regular;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.PathfinderGoalRandomMovement;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.Ant;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.EntityAnt;
import net.minecraft.server.v1_12_R1.PathfinderGoalFloat;
import net.minecraft.server.v1_12_R1.PathfinderGoalRandomLookaround;
import org.bukkit.Location;

public class EntityRegularAnt extends EntityAnt {

    public EntityRegularAnt(Ant ant, Location spawnLocation,
                            Location midLocation) {
        super(ant, spawnLocation);
        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1, 128, midLocation));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
