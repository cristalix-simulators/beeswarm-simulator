package dev.matswuuu.beeswarm.bee.handler;

import dev.matswuuu.beeswarm.data.stat.StatName;
import dev.matswuuu.beeswarm.bee.event.BeeGatherEvent;
import dev.matswuuu.beeswarm.controller.bee.BeeEntityController;
import dev.matswuuu.beeswarm.controller.bee.handler.BeeGatherHandler;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.perk.Perk;
import dev.matswuuu.beeswarm.user.PollenManager;
import dev.matswuuu.beeswarm.user.PollenSource;
import dev.matswuuu.beeswarm.util.V3;
import dev.matswuuu.beeswarm.utils.CalculationUtil;
import dev.matswuuu.beeswarm.utils.GamePlayerUtil;
import dev.matswuuu.sprukkit.scheduler.SchedulerService;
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
    SchedulerService schedulerService;

    public ServerBeeGatherHandler(BeeEntityController beeEntityController,
                                  FieldService fieldService,
                                  PollenManager pollenManager,
                                  SchedulerService schedulerService) {
        super(beeEntityController);
        this.fieldService = fieldService;
        this.pollenManager = pollenManager;
        this.schedulerService = schedulerService;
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
                Set.of(gamePlayer.getSubscriptions().containsKey(Perk.DOUBLE_POLLEN) ? 4D : 1D),
                bee.getGatherAmount()
        );
        var pollenData = pollenManager.collectPollen(gamePlayer, flowerBlock, PollenSource.BEE, collected);
        if (pollenData.source() != null) {
            schedulerService.runTask(() -> new BeeGatherEvent(gamePlayer, bee, flowerBlock).callEvent());
        }
    }

}
