package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler;
import dev.matswuuu.beeswarm.entity.bee.EntityBee;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.data.StatName;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ServerBeeGatherHandler extends BeeGatherHandler {

    FieldService fieldService;
    PollenManager pollenManager;

    public ServerBeeGatherHandler(BeeEntityController beeEntityController,
                                  FieldService fieldService,
                                  PollenManager pollenManager) {
        super(beeEntityController);
        this.fieldService = fieldService;
        this.pollenManager = pollenManager;
    }

    @Override
    public void gather(UUID playerId, int beeIndex, V3 block) {
        var gamePlayer = GamePlayerUtil.getGamePlayer(playerId);
        var bee = gamePlayer.getBees().get(beeIndex);

        var world = gamePlayer.getPlayer().getWorld();
        var location = new Location(world, block.getX(), block.getY(), block.getZ());
        var flowerBlock = fieldService.getFlowerBlock(location);
        if (flowerBlock == null) return;

        var collected = CalculationUtil.calculate(
                gamePlayer,
                Map.of(),
                Set.of(StatName.BEE_POLLEN),
                Set.of(gamePlayer.getSubscriptions().containsKey("double_pollen") ? 2D : 1D),
                bee.getGatherAmount()
        );
        pollenManager.collectPollen(gamePlayer, flowerBlock, collected);
    }

}
