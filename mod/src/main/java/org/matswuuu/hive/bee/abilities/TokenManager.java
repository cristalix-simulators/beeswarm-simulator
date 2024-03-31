package org.matswuuu.hive.bee.abilities;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import dev.xdark.clientapi.math.AxisAlignedBB;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.hive.bee.BeeManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashSet;
import java.util.Set;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenManager implements EntityManager {
    Set<Token> tokens = new HashSet<>();
    BeeManager beeManager;

    public TokenManager(BeeManager beeManager) {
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

        val loc = EntityUtil.getEntityV3(bee.getEntity());
        val x = loc.getX();
        val y = loc.getY();
        val z = loc.getZ();

        val aabb = AxisAlignedBB.of(x, y, z, x + 1, y + 1, z + 1);
        val token = new Token(texture, tokenUuid, bee.getUuid(), loc, aabb);
        token.getEntity().teleport(x, y + 1, z);

        tokens.add(token);
    }

    private void remove(Token token) {
        tokens.removeIf(t -> t.equals(token));
        token.remove();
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
