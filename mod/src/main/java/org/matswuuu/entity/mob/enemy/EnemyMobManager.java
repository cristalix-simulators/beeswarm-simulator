package org.matswuuu.entity.mob.enemy;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import ru.cristalix.enginex.util.ModTransfer;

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

        ModTransfer.registerChannel("bss:upd_mob_health", this::updateMobHealth);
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

        new ModTransfer()
                .writeUUID(mob.getUuid())
                .send("bss:rem_target_mob");
    }

    private void updateMobHealth(ModTransfer data) {
        val uuid = data.readUUID();
        val health = data.readInt();

        val mob = mobs.get(uuid);
        if (mob != null) {
            mob.setHealth(health);

            if (health <= 0) mob.entityDies();
        }
    }

}