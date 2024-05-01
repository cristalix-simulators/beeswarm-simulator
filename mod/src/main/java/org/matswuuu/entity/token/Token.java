package org.matswuuu.entity.token;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Token extends AbstractEntity {
    long timeCreated = System.currentTimeMillis();
    double x;
    double y;
    double z;
    UUID ownerUuid;

    @NonFinal
    double animationStep;

    public Token(UUID tokenUuid, String world, ItemStack texture, UUID ownerUuid, double x, double y, double z) {
        super(tokenUuid, world, 0, texture, 2, 2);
        this.x = x;
        this.y = y;
        this.z = z;
        this.ownerUuid = ownerUuid;

        onEntityMoves(e -> {
            rotate();

            val current = System.currentTimeMillis();
            if (timeCreated < current - 5 * 1_000L) {
                entityDies();

                new ModTransfer()
                        .writeUUID(tokenUuid)
                        .send("bss:token_despawn");
            }
        });
        onCollisionStateChanges((e, state) -> {
            entityDies();

            new ModTransfer()
                    .writeUUID(tokenUuid)
                    .writeUUID(ownerUuid)
                    .writeDouble(x)
                    .writeDouble(y)
                    .writeDouble(z)
                    .send("bss:collect_token");
        });
    }

    @Override
    public void createEntity() {
        super.createEntity();
        entity.teleport(x, y, z);
    }

    public void rotate() {
        var yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;

        entity.setYaw(yaw);
        entity.teleport(x, y + 1 + Math.sin(animationStep / 3) * 0.2, z);

        if (animationStep >= Math.PI * Math.PI * 2) animationStep = 1;
        else animationStep += 0.01;
    }
}
