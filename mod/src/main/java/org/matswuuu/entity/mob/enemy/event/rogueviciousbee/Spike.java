package org.matswuuu.entity.mob.enemy.event.rogueviciousbee;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.ModTransfer;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Spike extends AbstractEntity {
    double x;
    double y;
    double z;

    protected Spike(String world, ItemStack texture, double x, double y, double z) {
        super(null, world, 0, texture, 3, 3);
        this.x = x;
        this.y = y;
        this.z = z;

        createEntity();

        onCollisionChanges((e, state) -> new ModTransfer().send("bss:spike_damage"));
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
