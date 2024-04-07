package org.matswuuu.entity.token;

import dev.xdark.clientapi.event.lifecycle.GameLoop;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class TokenManager {
    Map<UUID, Token> tokens = new HashMap<>();

    public TokenManager() {
        Enginex.registerEvent(GameLoop.class, (event) -> {
            val pAabb = Enginex.getPlayer().getEntityBoundingBox();

            for (val token : tokens.values()) {
                token.rotate();

                if (token.getEntity().getEntityBoundingBox().intersects(pAabb)) {
                    token.remove();

                    new ModTransfer()
                            .writeUUID(token.getUuid())
                            .writeDouble(token.getX())
                            .writeDouble(token.getY())
                            .writeDouble(token.getZ())
                            .send("bss:collect_token");
                }
            }
        });

        ModTransfer.registerChannel("bss:spawn_token", this::spawnToken);
    }

    public void spawnToken(ModTransfer data) {
        val texture = data.readItem();
        val uuid = data.readUUID();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val token = new Token(texture, uuid, x, y, z);
        tokens.put(uuid, token);
    }
}
