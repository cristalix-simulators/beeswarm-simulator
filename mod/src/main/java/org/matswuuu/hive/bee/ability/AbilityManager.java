package org.matswuuu.hive.bee.ability;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.entity.token.Token;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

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

        val token = new Ability(tokenUuid, world, texture, x, y + 0.5, z);
        val bee = beeManager.getBee(beeUuid);

        token.onEntityDie(e -> {
            entityManager.removeEntity(e);
            tokens.remove(bee);
        });

        tokens.put(bee, token);
    }

}
