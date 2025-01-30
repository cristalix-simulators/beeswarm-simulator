package dev.matswuuu.beeswarm.mod.handler.bee;

import dev.matswuuu.beeswarm.ModTransferChannel;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeAbilityHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.service.bee.BeeService;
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

    public ClientBeeAbilityHandler(BeeEntityController beeEntityController,
                                   BeeService beeService) {
        super(beeEntityController);
        this.beeService = beeService;
    }

    @Override
    protected V3 getToken(UUID playerId, int beeIndex) {
        val token = beeService.getToken(beeIndex);
        if (token == null) return null;

        val location = token.getLocation();
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    protected void spawnToken(UUID playerId, int beeIndex) {
        val token = beeService.removeToken(beeIndex);
        token.setTimeCreated(System.currentTimeMillis());
        ModTransferManager.get().send(
                ModTransferChannel.HIVE_BEE_TOKEN_AVAILABLE_FOR_COLLECTION, token.getUuid());
        Enginex.getMinecraft().execute(() -> new EntitySpawnEvent<>(token).call());
    }

}
