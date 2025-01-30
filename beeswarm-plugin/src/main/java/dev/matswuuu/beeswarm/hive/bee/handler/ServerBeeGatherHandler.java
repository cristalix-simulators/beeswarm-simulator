package dev.matswuuu.beeswarm.hive.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.message.CursorMessageManager;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeGatherHandler extends BeeGatherHandler {

    FieldService fieldService;
    PollenManager pollenManager;
    CursorMessageManager cursorMessageManager;

    public ServerBeeGatherHandler(BeeEntityController beeEntityController,
                                  FieldService fieldService,
                                  PollenManager pollenManager,
                                  CursorMessageManager cursorMessageManager) {
        super(beeEntityController);
        this.fieldService = fieldService;
        this.pollenManager = pollenManager;
        this.cursorMessageManager = cursorMessageManager;
    }

    @Override
    public void gather(UUID playerId, int beeIndex, V3 block) {
        var user = GamePlayerUtil.getGamePlayer(playerId);
        var bee = user.getBees().get(beeIndex);

        var world = user.getPlayer().getWorld();
        var location = new Location(world, block.getX(), block.getY(), block.getZ());
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock == null) return;

        var pollen = bee.getGatherAmount() * user.getStatMap().getValue(StatName.BEE_POLLEN) *
                (bee.isGifted() ? 1.5 : 1);

        var hasSubscription = user.getSubscriptions().containsKey("double_pollen");
        if (hasSubscription) pollen *= 2;
        var pollenAndHoney = pollenManager.collectPollen(user, flowerBlock, pollen);
        cursorMessageManager.send(user, pollenAndHoney[0], pollenAndHoney[1]);
    }

}
