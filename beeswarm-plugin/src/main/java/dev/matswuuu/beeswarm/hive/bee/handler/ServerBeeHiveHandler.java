package dev.matswuuu.beeswarm.hive.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.hive.slot.SlotManager;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeHiveHandler extends BeeHiveHandler {

    SlotManager slotManager;
    PollenConversionService conversionService;

    public ServerBeeHiveHandler(BeeEntityController beeEntityController,
                                SlotManager slotManager,
                                PollenConversionService conversionService) {
        super(beeEntityController);
        this.slotManager = slotManager;
        this.conversionService = conversionService;
    }

    @Override
    public V3 getHiveSlotPosition(int beeIndex) {
        var location = slotManager.getHiveSlot(beeIndex);
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public void makeHoney(UUID playerId, int beeIndex) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
        var bee = user.getBees().get(beeIndex);
        conversionService.convert(user, bee);
    }

}
