package org.matswuuu.hive.bee.ability;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.token.TokenManager;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.hive.bee.ability.beamstorm.BeamStormManager;
import org.matswuuu.hive.bee.ability.tokenlink.TokenLinkManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class AbilityManager {

    BeeManager beeManager;
    TokenManager tokenManager;

    public AbilityManager(BeeManager beeManager, TokenManager tokenManager) {
        this.beeManager = beeManager;
        this.tokenManager = tokenManager;

        new TokenLinkManager(beeManager);
        new BeamStormManager();

        ModTransfer.registerChannel("bss:spawn_bee_token", this::createToken);
    }

    private void createToken(ModTransfer data) {
        val tokenUuid = data.readUUID();
        val world = data.readString();
        val texture = data.readItem();
        val beeUuid = data.readUUID();
        val playerUuid = Enginex.getPlayer().getUniqueID();
        val bee = beeManager.getBee(beeUuid);
        val loc = bee.getEntityV3();
        val tokens = beeManager.getTokens();

        val token = tokenManager.spawnToken(tokenUuid, world, texture, playerUuid,
                loc.getX(), V3.playerPos.getY() - 1, loc.getZ());
        token.onEntityDies(tokens::remove);

        tokens.add(token);
    }

}
