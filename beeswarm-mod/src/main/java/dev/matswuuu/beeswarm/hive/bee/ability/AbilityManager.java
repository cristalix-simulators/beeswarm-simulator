package dev.matswuuu.beeswarm.hive.bee.ability;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import dev.matswuuu.sprukkit.entity.EntityManager;
import dev.matswuuu.sprukkit.hive.bee.BeeManager;
import dev.matswuuu.sprukkit.injection.InitializableManager;
import dev.matswuuu.sprukkit.utils.AdvancedModTransfer;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public final class AbilityManager implements InitializableManager {

    EntityManager entityManager;
    BeeManager beeManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:spawn_bee_token", this::createToken);
    }

    private void createToken(AdvancedModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val beeUuid = data.readUUID();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();
        val tokens = beeManager.getTokens();

        val token = new Ability(tokenUuid, world, texture, x, y + 0.3, z);
        val bee = beeManager.getBee(beeUuid);

        token.onEntityDie(e -> {
            entityManager.removeEntity(e);
            tokens.remove(bee);
        });

        tokens.put(bee, token);
    }

}
