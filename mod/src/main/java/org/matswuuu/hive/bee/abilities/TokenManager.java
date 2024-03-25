package org.matswuuu.hive.bee.abilities;

import dev.xdark.clientapi.entity.EntityArmorStand;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.inventory.EntityEquipmentSlot;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityManagerImpl;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenManager implements EntityManager {
    Set<Token> tokens = new HashSet<>();
    EntityManagerImpl entityManager;
    BeeManager beeManager;

    public TokenManager(EntityManagerImpl entityManager, BeeManager beeManager) {
        this.entityManager = entityManager;
        this.beeManager = beeManager;

        Enginex.registerEvent(GameLoop.class, (event) -> {
            val pAabb = Enginex.getPlayer().getEntityBoundingBox();

            for (val token : tokens) {
                rotate(token);

                if (token.getAabb().intersects(pAabb)) {
                    remove(token);

                    val loc = token.getLoc();
                    new ModTransfer()
                            .writeUUID(token.getUuid())
                            .writeUUID(token.getBeeUuid())
                            .writeDouble(loc.getX())
                            .writeDouble(loc.getY())
                            .writeDouble(loc.getZ())
                            .send("bss:collect_token");
                }
            }
        });

        ModTransfer.registerChannel("bss:create_token", this::createEntity);
    }

    @Override
    public void createEntity(ModTransfer data) {
        val texture = data.readItem();
        val tokenUuid = data.readUUID();
        val bee = beeManager.getBee(data.readUUID());

        val loc = getEntityV3(bee.getEntity());
        val x = loc.getX();
        val y = loc.getY();
        val z = loc.getZ();

        val ep = Enginex.getClientApi().entityProvider();
        val world = Enginex.getWorld();
        val entity = (EntityArmorStand) ep.newEntity(EntityProvider.ARMOR_STAND, world);
        entity.setNoGravity(false);
        entity.setEntityId((int) (-Math.random() * 100_000));
        entity.setInvisible(true);
        entity.setSmall(true);
        entity.setSize(2f, 2f);
        entity.teleport(x, y + 1, z);
        entity.setItemInSlot(EntityEquipmentSlot.HEAD, texture);

        val aabb = AxisAlignedBB.of(x, y, z, x + 1, y + 1, z + 1);
        val token = new Token(entity, tokenUuid, bee.getUuid(), loc, aabb);

        entityManager.spawnEntity(token);
        tokens.add(token);
    }

    private void remove(Token token) {
        tokens.removeIf(t -> t.equals(token));
        entityManager.removeEntity(token);
    }

    private void rotate(Token token) {
        val current = System.currentTimeMillis();
        if (token.getTimeCreated() < current - 1_000 * 5)
            remove(token);

        val entity = token.getEntity();
        var yaw = entity.getPrevRotationYaw() + 5;
        if (yaw > 360) yaw = 0;

        entity.setYaw(yaw);
    }
}
