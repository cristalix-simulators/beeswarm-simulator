package dev.matswuuu.beeswarm.entity.mob.enemy;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EnemyMobManager implements InitializableManager {

    Map<UUID, EnemyMob> mobs = new HashMap<>();
    EntityManager entityManager;
    BeeManager beeManager;

    @NonFinal
    List<EnemyMob> targets;

    @Override
    public void initialize() {
        this.targets = beeManager.getTargetMobs();

        AdvancedModTransfer.registerChannel("bss:upd_mob_health", this::updateMobHealth);
        AdvancedModTransfer.registerChannel("bss:remove_mob", this::entityDie);
    }

    public void addEntity(EnemyMob mob) {
        mobs.put(mob.getUuid(), mob);
        entityManager.addEntity(mob);
        targets.add(mob);
    }

    public void removeEntity(EnemyMob mob) {
        mobs.remove(mob.getUuid());
        entityManager.removeEntity(mob);
        targets.remove(mob);

        new AdvancedModTransfer()
                .writeUUID(mob.getUuid())
                .send("bss:rem_target_mob");
    }

    private void updateMobHealth(AdvancedModTransfer data) {
        val uuid = data.readUUID();
        val health = data.readInt();

        val mob = mobs.get(uuid);
        if (mob != null) {
            mob.setHealth(health);

            if (health <= 0) mob.entityDie();
        }
    }

    private void entityDie(AdvancedModTransfer data) {
        val mob = (EnemyMob) entityManager.getEntity(data.readUUID());
        if (mob == null) return;

        mob.entityDie();
        removeEntity(mob);
    }

}