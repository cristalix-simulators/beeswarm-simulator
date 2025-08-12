package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.MessageChannel;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeHiveHandler;
import dev.matswuuu.beeswarm.hive.PollenConversionService;
import dev.matswuuu.beeswarm.hive.slot.HiveSlotService;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.modtransfer.ModTransferManager;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeHiveHandler extends BeeHiveHandler {

    HiveSlotService hiveSlotService;
    PollenConversionService conversionService;

    public ServerBeeHiveHandler(BeeEntityController beeEntityController,
                                HiveSlotService hiveSlotService,
                                PollenConversionService conversionService) {
        super(beeEntityController);
        this.hiveSlotService = hiveSlotService;
        this.conversionService = conversionService;
    }

    @Override
    public V3 getHiveSlotPosition(int beeIndex) {
        var location = hiveSlotService.getHiveSlot(beeIndex);
        return new V3(location.getX(), location.getY(), location.getZ());
    }

    @Override
    public void makeHoney(UUID playerId, int beeIndex) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
        var bee = user.getBees().get(beeIndex);
        conversionService.convert(user, bee);
    }

    @Override
    public void setConverting(UUID playerId, boolean converting) {
        super.setConverting(playerId, converting);
        ModTransferManager.get().send(MessageChannel.HIVE_CONVERT, playerId, converting);
    }

}
