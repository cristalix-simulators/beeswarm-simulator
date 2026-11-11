package dev.matswuuu.simulator.beeswarm.buffitem;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.buff.Buff;
import dev.matswuuu.simulator.beeswarm.buff.BuffService;
import dev.matswuuu.simulator.beeswarm.buffitem.config.BuffItemDefinition;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerService;
import dev.matswuuu.simulator.game.GameObjectService;
import dev.matswuuu.simulator.game.UseItemHandler;
import dev.matswuuu.simulator.notification.NotificationService;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.requirement.RequirementService;

import java.util.Optional;

/**
 * Gives the player the buff of a used {@link BuffItem}, named after the item, through
 * {@link BuffService}: every item used adds a stack and restarts the duration.
 *
 * <p>Only the items that add a stack are taken. Once the buff has its max stacks, a use takes one
 * item and only restarts the duration.
 *
 * <p>An item whose {@code unusable} lists an active buff is refused, and nothing is taken.
 */
public class UseBuffItemHandler extends UseItemHandler<BeeSwarmPlayer, BuffItem> {

    private final BuffService buffService;
    private final GameObjectService gameObjectService;

    public UseBuffItemHandler(BeeSwarmPlayerService playerService,
                              MessageService messageService,
                              RequirementService requirementService,
                              BuffService buffService,
                              GameObjectService gameObjectService) {
        super(playerService, messageService, requirementService);
        this.buffService = buffService;
        this.gameObjectService = gameObjectService;
    }

    @Override
    protected BigNumber onUseItem(BeeSwarmPlayer simulatorPlayer, BuffItem item, BigNumber quantity) {
        Optional<String> blocking = findBlockingBuff(simulatorPlayer, item);
        if (blocking.isPresent()) {
            NotificationService.fail(simulatorPlayer, "§cНельзя использовать «%s» вместе с «%s»!",
                    item.getDisplayName(), displayName(blocking.get()));
            return BigNumber.ZERO;
        }

        int maxStacks = Math.max(1, item.getMaxStacks());
        int stacks = simulatorPlayer.getBuff(item.getName())
                .map(Buff::stacks)
                .orElse(0);
        int room = Math.max(1, maxStacks - stacks);
        int used = (int) Math.min(room, Math.min(quantity.toDouble(), item.getQuantity().toDouble()));

        for (int i = 0; i < used; i++) {
            buffService.apply(simulatorPlayer, item.getName(), item.getDisplayName(), item.getTextureDisplay(),
                    item.getStats(), item.getDuration(), maxStacks);
        }
        return new BigNumber(used);
    }

    /**
     * The buff this item cannot be used with that the player still has. A buff that ran out but has
     * not been swept by {@link BuffService#tick()} does not block.
     */
    private Optional<String> findBlockingBuff(BeeSwarmPlayer simulatorPlayer, BuffItem item) {
        long now = System.currentTimeMillis();
        return item.getUnusable().stream()
                .filter(name -> simulatorPlayer.getBuff(name)
                        .filter(buff -> !buff.isExpired(now))
                        .isPresent())
                .findFirst();
    }

    private String displayName(String itemName) {
        return gameObjectService.<BuffItem, BuffItemDefinition>getDefinition(itemName)
                .map(BuffItemDefinition::getDisplayName)
                .orElse(itemName);
    }

}
