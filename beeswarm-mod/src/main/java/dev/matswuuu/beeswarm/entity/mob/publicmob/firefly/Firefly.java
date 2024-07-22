package dev.matswuuu.beeswarm.entity.mob.publicmob.firefly;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.mob.publicmob.PublicMob;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Firefly extends PublicMob {

    boolean intersected;
    boolean day;

    protected Firefly(UUID uuid, String world, ItemStack texture) {
        super(uuid, world, 0.02, texture, 2, 2);

        onEntityMove(e -> move());
        onCollisionStateChange((e, state) -> {
            if ((targets.size() > 3) || day) return;

            new ModTransfer()
                    .writeUUID(uuid)
                    .writeBoolean(state)
                    .send("bss:bb_intersects");
        });
        onWorldChange((e, previousWorldName, currentWorldName) -> {
            if (currentWorldName.equals(world))
                createEntity();
            else
                removeEntity();
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(0, 150, 0);
    }

    public void move() {
        if (!alive) return;

        val target = targets.get(0);
        val loc = getEntityV3();

        if (loc.squaredDistance(target) < 0.01) {
            if (targets.size() > 1)
                targets.remove(0);

            if (day) {
                for (val consumer : entityDieListeners)
                    consumer.accept(this);
            }

            entity.setYaw(entity.getPrevRotationYaw() + 5);
            return;
        }

        val yaw = getYaw(target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        val vector = loc.clone().subtract(target).normalize().multiply(-speed).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);
        lastLoc = new V3(x, y, z);
    }

}
