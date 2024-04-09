package org.matswuuu.entity.mob.enemy;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.event.EventMobManager;
import org.matswuuu.entity.mob.enemy.event.rogueviciousbee.RogueViciousBeeManager;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;
import java.util.function.Consumer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager {
    EntityManager entityManager;
    BeeManager beeManager;

    public EnemyMobManager(EntityManager entityManager, BeeManager beeManager)  {
        this.beeManager = beeManager;
        this.entityManager = entityManager;

        new EventMobManager(entityManager);

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val mob : new HashSet<>(entityManager.getEntities().values())) {
                if (!(mob instanceof EnemyMob)) continue;

                val enemyMob = (EnemyMob) mob;
                if (enemyMob.getHealth() <= 0) {
                    new ModTransfer()
                            .writeUUID(mob.getUuid())
                            .send("bss:defeat_mob");

                   mob.die();
                }
            }
        });
    }

    public void removeMob(EnemyMob mob) {
        entityManager.removeEntity(mob);
        beeManager.getTargetMobs().removeIf(m -> m.equals(mob));
    }
}
