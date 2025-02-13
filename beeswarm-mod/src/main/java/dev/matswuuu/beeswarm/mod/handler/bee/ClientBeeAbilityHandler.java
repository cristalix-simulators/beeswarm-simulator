package dev.matswuuu.beeswarm.mod.handler.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
import dev.matswuuu.beeswarm.mod.service.token.TokenService;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientBeeAbilityHandler extends BeeAbilityHandler {

    BeeService beeService;
    TokenService tokenService;

    public ClientBeeAbilityHandler(BeeEntityController beeEntityController,
                                   BeeService beeService,
                                   TokenService tokenService) {
        super(beeEntityController);
        this.beeService = beeService;
        this.tokenService = tokenService;
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
        val bee = beeService.getBee(beeIndex);
        val token = bee.getToken();
        if (token == null) return null;

        val v3 = token.getPos();
        return new V3(v3.getX(), v3.getY(), v3.getZ());
    }

    @Override
    protected void spawnToken(UUID playerId, int beeIndex) {
        val bee = beeService.getBee(beeIndex);
        val token = bee.getToken();
        bee.setToken(null);
        tokenService.spawnToken(token);
    }

}
