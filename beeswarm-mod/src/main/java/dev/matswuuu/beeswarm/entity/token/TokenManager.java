package dev.matswuuu.beeswarm.entity.token;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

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

        val token = new Token(tokenUuid, world, texture, x, y, z);
        token.onEntityDie(e -> entityManager.removeEntity(token));

        entityManager.addEntity(token);
    }

}
