package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SmallSpike extends AbstractEntity {
    double x;
    double y;
    double z;

    protected SmallSpike(String world, ItemStack texture, double x, double y, double z) {
        super(null, world,0, texture, 2, 2);
        this.x = x;
        this.y = y;
        this.z = z;

        createEntity();

        onCollisionChanges((e, state) -> die());
        onWorldChanges((e, previousWorldName, currentWorldName) -> {
            if (currentWorldName.equals(world))
                createEntity();
            else
                remove();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x, y, z);
    }
}
