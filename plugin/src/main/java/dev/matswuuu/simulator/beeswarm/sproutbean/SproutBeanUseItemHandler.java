package dev.matswuuu.simulator.beeswarm.sproutbean;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.beeswarm.sprout.SproutService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.requirement.RequirementService;

import java.util.Optional;

/**
 * Plants a used {@link SproutBean} on the field the player stands on: the sprout that grows out of
 * it is rolled by {@link SproutService#spawnSprout(SproutBean, Field, java.util.UUID)} — every use plants one bean
 * and spawns one sprout.
 *
 * <p>A use is refused, and nothing is taken, when the player is not standing on a field, the field
 * is one of {@link dev.matswuuu.simulator.beeswarm.sprout.config.SproutConfig#getDisallowedFields()},
 * or a sprout already grows on it.
 */
public class SproutBeanUseItemHandler extends UseItemHandler<BeeSwarmPlayer, SproutBean> {

    private final SproutService sproutService;
    private final FieldService fieldService;

    public SproutBeanUseItemHandler(BeeSwarmPlayerService playerService,
                                    MessageService messageService,
                                    RequirementService requirementService,
                                    SproutService sproutService,
                                    FieldService fieldService) {
        super(playerService, messageService, requirementService);
        this.sproutService = sproutService;
        this.fieldService = fieldService;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, SproutBean item, BigNumber quantity) {
        Optional<Field> field = fieldService.getFieldAt(simulatorPlayer.getPlayer().getLocation());
        if (field.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cИспользовать «%s» можно, только стоя на цветочном поле!",
                    item.getDisplayName());
            return BigNumber.ZERO;
        }
        if (!sproutService.isAllowedField(field.get())) {
            NotificationService.fail(simulatorPlayer, "§cНа этом поле нельзя посадить росток!");
            return BigNumber.ZERO;
        }
        if (sproutService.getSprout(field.get()).isPresent()) {
            NotificationService.fail(simulatorPlayer, "§cНа этом поле уже растёт проросток!");
            return BigNumber.ZERO;
        }

        sproutService.spawnSprout(item, field.get(), simulatorPlayer.getId());
        return new BigNumber(1);
    }

}
