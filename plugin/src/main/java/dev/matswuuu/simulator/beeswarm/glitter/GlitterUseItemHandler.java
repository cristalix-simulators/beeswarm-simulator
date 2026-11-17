package dev.matswuuu.simulator.beeswarm.glitter;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.buff.BuffService;
import dev.matswuuu.simulator.beeswarm.field.Field;
import dev.matswuuu.simulator.beeswarm.field.FieldBoostPayload;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.world.zone.WorldZone;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;

/**
 * Boosts the field the player stands on with a used {@link Glitter}: the player gets a buff of its
 * stats through {@link BuffService}, named after the item, that only counts while they stand on the
 * field, see {@link BeeSwarmPlayer#getStandingField()}, and shown with the field's texture. It never stacks: a use restarts the duration, and a use on another field moves
 * the buff there. Every use takes one item.
 *
 * <p>The player's client sprinkles glitter over the field for as long as the buff lasts, see
 * {@link FieldBoostPayload}.
 *
 * <p>A use is refused, and nothing is taken, when the player is not standing on a field.
 */
public class GlitterUseItemHandler extends UseItemHandler<BeeSwarmPlayer, Glitter> {

    private final MessageService messageService;
    private final BuffService buffService;
    private final FieldService fieldService;

    public GlitterUseItemHandler(BeeSwarmPlayerService playerService,
                                 MessageService messageService,
                                 RequirementService requirementService,
                                 BuffService buffService,
                                 FieldService fieldService) {
        super(playerService, messageService, requirementService);
        this.messageService = messageService;
        this.buffService = buffService;
        this.fieldService = fieldService;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, Glitter item, BigNumber quantity) {
        Player player = simulatorPlayer.getPlayer();
        Optional<Field> field = fieldService.getFieldAt(player.getLocation());
        if (field.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cИспользовать «%s» можно, только стоя на цветочном поле!",
                    item.getDisplayName());
            return BigNumber.ZERO;
        }

        Field boosted = field.get();
        String fieldName = boosted.getName();
        buffService.apply(
                simulatorPlayer,
                item.getName(),
                "%s: %s".formatted(item.getDisplayName(), boosted.getDisplayName()),
                boosted.getTextureDisplay(),
                item.getStats(),
                item.getDuration(),
                1,
                standing -> fieldName.equals(standing.getStandingField())
        );

        WorldZone zone = boosted.getZone();
        messageService.send(player, FieldBoostPayload.CHANNEL, new FieldBoostPayload(
                item.getName(),
                List.of(new FieldBoostPayload.Zone(MessageUtils.toArray(zone.getMin()), MessageUtils.toArray(zone.getMax()))),
                item.getDuration().toMillis()
        ));
        return new BigNumber(1);
    }

}
