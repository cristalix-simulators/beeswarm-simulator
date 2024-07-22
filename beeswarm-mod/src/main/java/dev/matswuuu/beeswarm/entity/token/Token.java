package dev.matswuuu.beeswarm.entity.token;

import dev.xdark.clientapi.item.ItemStack;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import dev.matswuuu.sprukkit.entity.AbstractEntity;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public class Token extends AbstractEntity {

    double x;
    double y;
    double z;

    @Setter
    @NonFinal
    long timeCreated = System.currentTimeMillis();
    @NonFinal
    double animationStep;

    public Token(UUID tokenUuid, String world, ItemStack texture, double x, double y, double z) {
        super(tokenUuid, world, 0, texture, 0.1f, 0.1f);
        this.x = x;
        this.y = y;
        this.z = z;

        onEntityMove(e -> {
            rotate();

            val current = System.currentTimeMillis();
            if (timeCreated < current - 5 * 1_000L) entityDie();
        });
        onCollisionStateChange((e, state) -> entityDie());
        onWorldChange((e, previousWorld, currentWorld) -> entityDie());
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x, y, z);
    }

    public void rotate() {
        if (!alive) return;

        var yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;

        entity.setYaw(yaw);
        entity.teleport(x, y + Math.sin(animationStep / 3) * 0.2, z);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
        else animationStep += 0.01;
    }

}
