package org.matswuuu.entity.mob.enemy;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.mob.enemy.event.EventMob;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EnemyMobManager {
    Map<UUID, EnemyMob> mobs = new HashMap<>();
    EntityManager entityManager;
    BeeManager beeManager;

    List<EnemyMob> targets;

    public EnemyMobManager(EntityManager entityManager, BeeManager beeManager)  {
        this.beeManager = beeManager;
        this.entityManager = entityManager;

        this.targets = beeManager.getTargetMobs();

        Enginex.registerEvent(GameLoop.class, event -> {
            for (val mob : new HashSet<>(mobs.values())) {
                if (mob instanceof EventMob) continue;

                if (mob.getHealth() <= 0) {
                    new ModTransfer()
                            .writeUUID(mob.getUuid())
                            .send("bss:defeat_mob");

                   mob.entityDies();
                }
            }
        });
    }

    public void addEntity(EnemyMob mob) {
        mobs.put(mob.getUuid(), mob);
        entityManager.addEntity(mob);
        targets.add(mob);
//
//        mob.onVisibilityStateChanges((e, state) -> {
//            if (state && !targets.contains(mob)) targets.add(mob);
//            else targets.remove(mob);
//        });
    }

    public void removeEntity(EnemyMob mob) {
        mobs.remove(mob.getUuid());
        entityManager.removeEntity(mob);
        targets.remove(mob);
    }
}