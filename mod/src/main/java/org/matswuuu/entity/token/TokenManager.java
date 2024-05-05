package org.matswuuu.entity.token;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class TokenManager {

    Map<UUID, Token> tokens = new HashMap<>();
    EntityManager entityManager;

    public TokenManager(EntityManager entityManager) {
        this.entityManager = entityManager;

        ModTransfer.registerChannel("bss:spawn_token", this::spawnToken);
    }

    private void spawnToken(ModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();

        spawnToken(tokenUuid, world, texture, x, y, z);
    }

    public Token spawnToken(UUID tokenUuid, String world, ItemStack texture,
                           double x, double y, double z) {
        val token = new Token(tokenUuid, world, texture, x, y, z);
        token.onEntityDies(e -> {
            tokens.remove(tokenUuid);
            entityManager.removeEntity(token);
        });

        entityManager.addEntity(token);
        tokens.put(tokenUuid, token);

        return token;
    }

}
