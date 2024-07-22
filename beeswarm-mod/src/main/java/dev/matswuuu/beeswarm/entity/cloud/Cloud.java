package dev.matswuuu.beeswarm.entity.cloud;

import dev.xdark.clientapi.item.ItemStack;
import dev.xdark.clientapi.util.ParticleType;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import dev.matswuuu.sprukkit.entity.AbstractEntity;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.List;
import java.util.Random;
import java.util.UUID;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Cloud extends AbstractEntity {

    long timeCreated = System.currentTimeMillis();
    int duration;
    List<V3> locs;

    @NonFinal
    V3 target;
    @NonFinal
    boolean intersected;

    protected Cloud(UUID uuid, String world, ItemStack texture, int duration, List<V3> locs) {
        super(uuid, world, 0.005, texture, 4, 3);
        this.duration = duration * 1_000;
        this.locs = locs;

        onEntityMove(e -> move());
        onCollisionStateChange((e, state) ->
                new ModTransfer()
                        .writeUUID(uuid)
                        .writeBoolean(state)
                        .send("bss:bb_intersects"));
    }

    public void move() {
        if (timeCreated < System.currentTimeMillis() - duration) {
            removeEntity();
            return;
        }

        val random = new Random();
        if (target == null)
            target = locs.get(random.nextInt(locs.size()));

        val loc = getEntityV3();

        val yaw = getYaw(target);
        entity.setYaw(yaw);
        entity.setRotationYawHead(yaw);

        if (loc.squaredDistance(target) < 0.01) {
            target = null;
            return;
        }

        val vector = loc.clone().subtract(target).normalize().multiply(-speed).add(loc);
        val x = vector.getX();
        val y = vector.getY();
        val z = vector.getZ();

        entity.teleport(x, y, z);

        val particleX = x + random.nextDouble();
        val particleY = y + random.nextDouble() + 5;
        val particleZ = z + random.nextDouble();

        Enginex.getMinecraft().getParticleManager().spawnEffectParticle(
                ParticleType.CLOUD, particleX, particleY, particleZ, 0, 0, 0);
    }

}
