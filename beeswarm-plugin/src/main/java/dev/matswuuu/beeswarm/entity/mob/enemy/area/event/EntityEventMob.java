package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.PathfinderGoalRandomMovement;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import dev.matswuuu.sprukkit.library.util.boundingbox.CylinderBB;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityEventMob extends EntityEnemyMob {

    CylinderBB area;

    public EntityEventMob(EventMob enemyMob, Location spawnLocation) {
        super(enemyMob, spawnLocation);
        var field = enemyMob.getField();
        this.area = field.getBoundingBox();

        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1.15, 128, area.getMid()));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
