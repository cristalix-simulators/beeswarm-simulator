package dev.matswuuu.simulator.beeswarm.gumdrop;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;

import java.util.Optional;

/**
 * Drops the gumdrops of a used {@link Gumdrop} on the field the player stands on through
 * {@link GooService}. Every use takes one item.
 *
 * <p>A use is refused, and nothing is taken, when the player is not standing on a field.
 */
public class GumdropUseItemHandler extends UseItemHandler<BeeSwarmPlayer, Gumdrop> {

    private final GooService gooService;
    private final FieldService fieldService;

    public GumdropUseItemHandler(BeeSwarmPlayerService playerService,
                                 MessageService messageService,
                                 RequirementService requirementService,
                                 GooService gooService,
                                 FieldService fieldService) {
        super(playerService, messageService, requirementService);
        this.gooService = gooService;
        this.fieldService = fieldService;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, Gumdrop item, BigNumber quantity) {
        Optional<Field> field = fieldService.getFieldAt(simulatorPlayer.getPlayer().getLocation());
        if (field.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cИспользовать «%s» можно, только стоя на цветочном поле!",
                    item.getDisplayName());
            return BigNumber.ZERO;
        }

        gooService.drop(simulatorPlayer, field.get(), item);
        return new BigNumber(1);
    }

}
