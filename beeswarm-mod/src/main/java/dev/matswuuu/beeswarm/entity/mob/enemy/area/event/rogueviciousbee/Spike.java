package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import dev.matswuuu.sprukkit.entity.AbstractEntity;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Spike extends AbstractEntity {

    double x;
    double y;
    double z;

    protected Spike(String world, ItemStack texture, double x, double y, double z) {
        super(UUID.randomUUID(), world, 0, texture, 3, 3);
        this.x = x;
        this.y = y;
        this.z = z;

        onCollisionStateChange((e, state) -> new ModTransfer().send("bss:spike_damage"));
        onWorldChange((e, previousWorldName, currentWorldName) -> removeEntity());
        onVisibilityStateChange((e, state) -> {
            if (state) createEntity();
            else removeEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x, y, z);
    }

}
