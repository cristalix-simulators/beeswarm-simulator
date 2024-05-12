package org.matswuuu.hive.bee.ability;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.utils.AdvancedModTransfer;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class AbilityManager implements InitializableManager {

    BeeManager beeManager;
    TokenManager tokenManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:spawn_bee_token", this::createToken);
    }

    private void createToken(AdvancedModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val beeUuid = data.readUUID();
        val bee = beeManager.getBee(beeUuid);
        val loc = bee.getEntityV3();
        val tokens = beeManager.getTokens();

        val token = tokenManager.spawnToken(tokenUuid, world, texture,
                loc.getX(), V3.playerPos.getY() - 1, loc.getZ());
        token.onEntityDies(tokens::remove);

        tokens.add(token);
    }

}
