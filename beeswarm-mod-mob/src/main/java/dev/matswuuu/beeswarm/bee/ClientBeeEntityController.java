package dev.matswuuu.beeswarm.bee;

import dev.matswuuu.beeswarm.hive.HiveSlotService;
import dev.matswuuu.beeswarm.bee.handler.ClientBeeAbilityHandler;
import dev.matswuuu.beeswarm.bee.handler.ClientBeeAttackHandler;
import dev.matswuuu.beeswarm.bee.handler.ClientBeeGatherHandler;
import dev.matswuuu.beeswarm.bee.handler.ClientBeeHiveHandler;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.util.V3;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.BlockUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientBeeEntityController extends BeeEntityController implements Manager {


    public ClientBeeEntityController(BeeService beeService,
                                     TokenService tokenService,
                                     HiveSlotService hiveSlotService) {
        super();
        new ClientBeeGatherHandler(this);
        new ClientBeeAttackHandler(this, beeService);
        new ClientBeeAbilityHandler(this, beeService, tokenService);
        new ClientBeeHiveHandler(this, hiveSlotService);
    }

    @Override
    public V3 getPlayerPosition(UUID playerId) {
        val player = Enginex.getPlayer();
        return player == null ? new V3() : new V3(player.getX(), player.getY(), player.getZ());
    }

    @Override
    public int getBlockId(UUID playerId, int x, int y, int z) {
        return BlockUtils.getBlockId(x, y, z);
    }

}
