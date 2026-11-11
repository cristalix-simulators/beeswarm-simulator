package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.pollen.PollenConversionService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;

/**
 * Converts all the pollen in the player's bag into honey at once through
 * {@link PollenConversionService}, as if the bees had converted it at the hive. Every use takes one item.
 *
 * <p>A use is refused, and nothing is taken, when the bag has no pollen.
 */
public class InstantConverterUseItemHandler extends UseItemHandler<BeeSwarmPlayer, InstantConverter> {

    private final PollenConversionService pollenConversionService;

    public InstantConverterUseItemHandler(BeeSwarmPlayerService playerService,
                                          MessageService messageService,
                                          RequirementService requirementService,
                                          PollenConversionService pollenConversionService) {
        super(playerService, messageService, requirementService);
        this.pollenConversionService = pollenConversionService;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, InstantConverter item, BigNumber quantity) {
        BigNumber pollen = pollenConversionService.getPollen(simulatorPlayer);
        if (pollen.lessThanOrEqual(BigNumber.ZERO)) {
            NotificationService.fail(simulatorPlayer, "§cВ вашей сумке нет пыльцы для конвертации!");
            return BigNumber.ZERO;
        }

        BigNumber taken = pollenConversionService.takePollen(simulatorPlayer, pollen);
        pollenConversionService.makeHoney(simulatorPlayer, taken);
        return new BigNumber(1);
    }

}
