package dev.matswuuu.beeswarm.mob.enemy.ant.regular;

import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.PathfinderGoalRandomMovement;
import dev.matswuuu.beeswarm.mob.enemy.ant.EntityAnt;
import net.minecraft.server.v1_12_R1.Entity;
import net.minecraft.server.v1_12_R1.PathfinderGoalFloat;
import net.minecraft.server.v1_12_R1.PathfinderGoalRandomLookaround;
import org.bukkit.Location;

public class EntityRegularAnt extends EntityAnt {

    public EntityRegularAnt(EnemyMob enemyMob, Location spawnLocation,
                            Location midLocation) {
        super(enemyMob, spawnLocation);
        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1, 128, midLocation));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
