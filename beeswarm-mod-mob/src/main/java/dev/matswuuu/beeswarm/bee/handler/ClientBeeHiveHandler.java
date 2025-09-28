package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.hive.HiveSlotService;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
import dev.matswuuu.beeswarm.util.V3;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.UUID;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ClientBeeHiveHandler extends BeeHiveHandler {

    HiveSlotService hiveSlotService;

    public ClientBeeHiveHandler(BeeEntityController beeEntityController,
                                HiveSlotService hiveSlotService) {
        super(beeEntityController);
        this.hiveSlotService = hiveSlotService;
    }

    @Override
    public V3 getHiveSlotPosition(int beeIndex) {
        val hiveSlot = hiveSlotService.getHiveSlot(beeIndex);
        val pos = hiveSlot.getMid();
        return new V3(pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    public void makeHoney(UUID playerId, int beeIndex) {
    }

}
