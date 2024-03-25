package org.matswuuu.mob.enemy;

import dev.xdark.clientapi.entity.Entity;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.mob.MobEntity;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public abstract class EnemyMob extends MobEntity {
    final V3 spawnLoc;
    final int despawnRadius;
    final int maxHealth;
    long health;
    ProgressBar progressBar;
    long lastAttack = 0;

    public EnemyMob(UUID uuid, double speed, Entity entity, V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, speed, entity);
        this.spawnLoc = spawnLoc;
        this.despawnRadius = despawnRadius;
        this.maxHealth = maxHealth;
        this.health = maxHealth;
    }
}
