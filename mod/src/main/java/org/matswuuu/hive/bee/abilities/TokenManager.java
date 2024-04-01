package org.matswuuu.hive.bee.abilities;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.EntityUtil;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.worlditem.WorldObjectManager;
import ru.cristalix.enginex.util.ModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class TokenManager implements EntityManager {
    WorldObjectManager worldObjectManager;
    BeeManager beeManager;

    public TokenManager(WorldObjectManager worldObjectManager, BeeManager beeManager) {
        this.worldObjectManager = worldObjectManager;
        this.beeManager = beeManager;

        worldObjectManager.onPlayerCollectWorldObject(worldItem -> {
            if (!(worldItem instanceof Token)) return;
            val token = (Token) worldItem;

            val loc = token.getLoc();
            new ModTransfer()
                    .writeUUID(token.getUuid())
                    .writeUUID(token.getBeeUuid())
                    .writeDouble(loc.getX())
                    .writeDouble(loc.getY())
                    .writeDouble(loc.getZ())
                    .send("bss:collect_token");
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

        val token = new Token(texture, tokenUuid, loc, x, y, z, bee.getUuid());
        worldObjectManager.add(token);
    }
}
