package dev.matswuuu.beeswarm.entity.mob.enemy.ant.flying;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.ant.EntityAnt;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

public class EntityFlyingAnt extends EntityAnt {

    public EntityFlyingAnt(EnemyMob enemyMob, Location spawnLocation) {
        super(enemyMob, spawnLocation);
    }

    @Override
    public void r() {
        super.r();
        goalSelector.a(1, new PathfinderGoalFloat(this));
        goalSelector.a(3, new PathfinderGoalLeapAtTarget(this, 0.4F));
        goalSelector.a(4, new PathfinderGoalFlyingAntAttack(this));
        goalSelector.a(8, new PathfinderGoalLookAtPlayer(this, EntityHuman.class, Float.MAX_VALUE));
    }

    private static class PathfinderGoalFlyingAntAttack extends PathfinderGoalMeleeAttack {

        public PathfinderGoalFlyingAntAttack(EntityFlyingAnt entity) {
            super(entity, 1, true);
        }

        public boolean b() {
            var f = this.b.aw();
            if (f >= 0.5F && this.b.getRandom().nextInt(100) == 0) return false;
            else return super.b();
        }

        public double a(EntityLiving entityliving) {
            return 4 + entityliving.width;
        }
    }

}
