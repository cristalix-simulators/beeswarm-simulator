package org.matswuuu.entity.token;

import dev.xdark.clientapi.item.ItemStack;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class TokenManager implements InitializableManager {

    EntityManager entityManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:spawn_token", this::spawnToken);
    }

    private void spawnToken(AdvancedModTransfer data) {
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
        token.onEntityDies(e -> entityManager.removeEntity(token));

        entityManager.addEntity(token);

        return token;
    }
    
}
