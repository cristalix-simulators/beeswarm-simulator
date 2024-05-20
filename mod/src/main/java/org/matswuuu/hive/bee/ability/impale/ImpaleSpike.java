package org.matswuuu.hive.bee.ability.impale;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.lwjgl.Sys;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class ImpaleSpike extends AbstractEntity {

    long timeCreated = System.currentTimeMillis();
    V3 loc;

    public ImpaleSpike(ItemStack texture, V3 loc) {
        super(UUID.randomUUID(), null, 0, texture, 3, 5);
        this.loc = loc;

        onWorldChange((e, previousWorld, nextWorld) -> entityDie());
        onEntityMove(e -> {
            if (timeCreated < System.currentTimeMillis() - 1_000 * 2) entityDie();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(loc.getX(), loc.getY(), loc.getZ());
        entity.scale(1, 5, 1);
    }

}
