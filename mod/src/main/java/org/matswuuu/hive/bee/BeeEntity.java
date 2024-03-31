package org.matswuuu.hive.bee;

import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import org.matswuuu.entity.EntityUtil;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public final class BeeEntity extends AbstractEntity {
    int damage;
    V3 gatheringBlock;
    boolean movingToPlayer;
    int rotations = 0;
    long lastAttack = 0;

    public BeeEntity(UUID uuid, ItemStack texture, int damage) {
        super(uuid,0.02, texture, 2f, 2f);
        this.damage = damage;

        teleportToPlayer();
    }

    private void teleportToPlayer() {
        val loc = EntityUtil.getEntityV3(Enginex.getPlayer());
        entity.teleport(loc.getX(), loc.getY(), loc.getZ());
    }

    @Override
    public void createEntity() {
        super.createEntity();
        teleportToPlayer();
    }
}
