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
        ModTransfer.registerChannel("bss:spawn_token", this::spawnToken);
    }

    public void spawnToken(ModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val ownerUuid = data.readUUID();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        val token = new Token(tokenUuid, world, texture, ownerUuid, x, y, z);
        tokens.put(tokenUuid, token);
    }
}
