package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallSpike extends AbstractEntity {
    double x;
    double y;
    double z;

    protected SmallSpike(String world, ItemStack texture, double x, double y, double z) {
        super(UUID.randomUUID(), world,0, texture, 2, 2);
        this.x = x;
        this.y = y;
        this.z = z;

        onWorldChanges((e, previousWorldName, currentWorldName) -> {
            if (currentWorldName.equals(world))
                createEntity();
            else
                removeEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x, y, z);
    }
}
