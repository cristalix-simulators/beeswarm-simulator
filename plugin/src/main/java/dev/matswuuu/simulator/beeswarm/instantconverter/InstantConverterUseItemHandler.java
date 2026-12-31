package dev.matswuuu.simulator.beeswarm.instantconverter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;

/**
 * Opens the instant converter menu for the used item. Nothing is taken here: the item is taken, and
 * the pollen converted, by {@link InstantConverterService#convert} once the player confirms.
 */
public class InstantConverterUseItemHandler extends UseItemHandler<BeeSwarmPlayer, InstantConverter> {

    private final InstantConverterMenu instantConverterMenu;

    public InstantConverterUseItemHandler(BeeSwarmPlayerService playerService,
                                          MessageService messageService,
                                          RequirementService requirementService,
                                          InstantConverterMenu instantConverterMenu) {
        super(playerService, messageService, requirementService);
        this.instantConverterMenu = instantConverterMenu;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, InstantConverter item, BigNumber quantity) {
        instantConverterMenu.open(simulatorPlayer, item.getName());
        return BigNumber.ZERO;
    }

}
