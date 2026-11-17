package dev.matswuuu.simulator.beeswarm.dice;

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

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

/**
 * Rolls a used {@link Dice}: picks {@link Dice#getFieldAmount() fieldAmount} distinct random fields
 * among the ones the player has access to, see {@link FieldService#getAvailableFields}, and gives the
 * player a buff of the dice's stats through {@link BuffService} that only counts while they stand on
 * one of those fields. Every dice gives the same buff, {@link Dice#BUFF_NAME}, so a roll replaces
 * the fields, stats and duration of the previous roll of any dice instead of stacking. Every use
 * takes one item.
 *
 * <p>The player's client sprinkles glitter over the boosted fields for as long as the buff lasts,
 * see {@link FieldBoostPayload}.
 *
 * <p>A use is refused, and nothing is taken, when the player has access to no field.
 */
public class DiceUseItemHandler extends UseItemHandler<BeeSwarmPlayer, Dice> {

    private final MessageService messageService;
    private final BuffService buffService;
    private final FieldService fieldService;

    public DiceUseItemHandler(BeeSwarmPlayerService playerService,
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
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, Dice item, BigNumber quantity) {
        List<Field> fields = fieldService.getAvailableFields(simulatorPlayer);
        if (fields.isEmpty()) {
            NotificationService.fail(simulatorPlayer, "§cНет доступных полей для «%s»!", item.getDisplayName());
            return BigNumber.ZERO;
        }

        Collections.shuffle(fields, ThreadLocalRandom.current());
        List<Field> rolled = fields.subList(0, Math.min(item.getFieldAmount(), fields.size()));
        Set<String> fieldNames = rolled.stream()
                .map(Field::getName)
                .collect(Collectors.toUnmodifiableSet());
        String fieldDisplayNames = rolled.stream()
                .map(Field::getDisplayName)
                .collect(Collectors.joining(", "));

        buffService.apply(
                simulatorPlayer,
                Dice.BUFF_NAME,
                "%s: %s".formatted(item.getDisplayName(), fieldDisplayNames),
                item.getTextureDisplay(),
                item.getStats(),
                item.getDuration(),
                1,
                standing -> fieldNames.contains(standing.getStandingField())
        );

        List<FieldBoostPayload.Zone> zones = rolled.stream()
                .map(field -> {
                    WorldZone zone = field.getZone();
                    return new FieldBoostPayload.Zone(MessageUtils.toArray(zone.getMin()), MessageUtils.toArray(zone.getMax()));
                })
                .toList();
        messageService.send(simulatorPlayer.getPlayer(), FieldBoostPayload.CHANNEL,
                new FieldBoostPayload(Dice.BUFF_NAME, zones, item.getDuration().toMillis()));

        NotificationService.success(simulatorPlayer, "§aВыпали поля: §f%s", fieldDisplayNames);
        return new BigNumber(1);
    }

}
