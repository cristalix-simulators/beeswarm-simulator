package org.matswuuu.mob.enemy.field;

import dev.xdark.clientapi.entity.Entity;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.mob.MobEntity;
import org.matswuuu.mob.enemy.EnemyMob;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class FieldMobEntity extends EnemyMob {
    public FieldMobEntity(UUID uuid, double speed, Entity entity, V3 spawnLoc,
                          int despawnRadius, int maxHealth) {
        super(uuid, speed, entity, spawnLoc, despawnRadius, maxHealth);
    }
}
