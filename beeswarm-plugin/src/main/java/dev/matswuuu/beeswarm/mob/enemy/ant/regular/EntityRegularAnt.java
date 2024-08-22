package dev.matswuuu.beeswarm.mob.enemy.ant.regular;

import dev.matswuuu.beeswarm.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.mob.enemy.PathfinderGoalRandomMovement;
import net.minecraft.server.v1_12_R1.PathfinderGoalFloat;
import net.minecraft.server.v1_12_R1.PathfinderGoalRandomLookaround;
import org.bukkit.Location;

public class EntityRegularAnt extends EntityEnemyMob {

    public EntityRegularAnt(EnemyMob enemyMob, Location spawnLocation) {
        super(enemyMob, spawnLocation);
        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 0.9, spawnLocation));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
