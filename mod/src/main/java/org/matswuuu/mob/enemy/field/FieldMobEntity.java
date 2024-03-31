package org.matswuuu.mob.enemy.field;

import dev.xdark.clientapi.item.ItemStack;
import lombok.Getter;
import lombok.Setter;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.mob.enemy.EnemyMob;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
public class FieldMobEntity extends EnemyMob {
    public FieldMobEntity(UUID uuid, double speed, ItemStack texture, float width, float height, V3 spawnLoc, int despawnRadius, int maxHealth) {
        super(uuid, speed, texture, width, height, spawnLoc, despawnRadius, maxHealth);
    }
}
