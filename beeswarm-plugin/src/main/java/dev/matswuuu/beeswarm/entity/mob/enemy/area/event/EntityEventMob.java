package dev.matswuuu.beeswarm.entity.mob.enemy.area.event;

import dev.matswuuu.beeswarm.entity.mob.enemy.EnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.EntityEnemyMob;
import dev.matswuuu.beeswarm.entity.mob.enemy.PathfinderGoalRandomMovement;
import dev.matswuuu.sprukkit.library.util.boundingbox.BoundingBox;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.*;
import org.bukkit.Location;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EntityEventMob extends EntityEnemyMob {

    BoundingBox area;

    public EntityEventMob(EnemyMob enemyMob, Location spawnLocation,
                          BoundingBox area) {
        super(enemyMob, spawnLocation);
        this.area = area;

        this.moveController = new ControllerMoveFlying(this);

        goalSelector.a(4, new PathfinderGoalRandomMovement(this, 1.15, 128, spawnLocation));
    }

    @Override
    public void r() {
        goalSelector.a(0, new PathfinderGoalFloat(this));
        goalSelector.a(5, new PathfinderGoalRandomLookaround(this));
    }

}
