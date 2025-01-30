package dev.matswuuu.beeswarm.mod.service.bee;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.mod.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.mod.handler.bee.ClientBeeAbilityHandler;
import dev.matswuuu.beeswarm.mod.handler.bee.ClientBeeAttackHandler;
import dev.matswuuu.beeswarm.mod.handler.bee.ClientBeeGatherHandler;
import dev.matswuuu.beeswarm.mod.handler.bee.ClientBeeHiveHandler;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.matswuuu.sprukkit.mod.util.BlockUtils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientBeeEntityController extends BeeEntityController implements Manager {

    // todo: remove later; is required for codegen
    @AutowiredBean
    BeeService beeService;
    @AutowiredBean
    HiveSlotService hiveSlotService;

    public ClientBeeEntityController(BeeService beeService,
                                     HiveSlotService hiveSlotService) {
        super();
        this.beeService = beeService;
        this.hiveSlotService = hiveSlotService;

        new ClientBeeGatherHandler(this);
        new ClientBeeAttackHandler(this, beeService);
        new ClientBeeAbilityHandler(this, beeService);
        new ClientBeeHiveHandler(this, hiveSlotService);
    }

    @Override
    public V3 getPlayerPosition(UUID playerId) {
        val player = Enginex.getPlayer();
        return new V3(player.getX(), player.getY(), player.getZ());
    }

    @Override
    public int getBlockId(UUID playerId, double x, double y, double z) {
        return BlockUtils.getBlockId(x, y, z);
    }

}
