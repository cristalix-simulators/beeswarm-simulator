package dev.matswuuu.simulator.beeswarm.bee.ability.tokenlink;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityService;
import dev.matswuuu.simulator.beeswarm.line.LineData;
import dev.matswuuu.simulator.beeswarm.line.LinesPayload;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.MessageUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects every other token of the owner through {@link BeeAbilityService}, each one applied by its
 * own handler, except other token links. A white line from the token link to each collected token is
 * drawn for {@value #LINE_DURATION_MILLIS} ms, seen by the owner only.
 */
public class TokenLinkAbilityHandler implements BeeAbilityHandler<TokenLinkAbility> {

    private static final float LINE_WIDTH = 3;
    private static final int LINE_COLOR = 0xFFFFFF;
    private static final long LINE_DURATION_MILLIS = 1500;
    /**
     * How high above the ground a line ends at a collected token.
     */
    private static final double LINE_END_HEIGHT = 0.3;

    private final BeeAbilityService beeAbilityService;
    private final MessageService messageService;

    public TokenLinkAbilityHandler(BeeAbilityService beeAbilityService, MessageService messageService) {
        this.beeAbilityService = beeAbilityService;
        this.messageService = messageService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<TokenLinkAbility> token) {
        List<AbilityToken<?>> collected = beeAbilityService.collectTokens(simulatorPlayer,
                other -> !(other.getAbility() instanceof TokenLinkAbility));
        if (collected.isEmpty()) return;

        double[] from = MessageUtils.toArray(token.getLocation());
        List<LineData> lines = new ArrayList<>(collected.size());
        for (AbilityToken<?> other : collected) {
            Location end = other.getLocation().clone().add(0, LINE_END_HEIGHT, 0);
            lines.add(new LineData(from, MessageUtils.toArray(end), LINE_WIDTH, LINE_COLOR, LINE_DURATION_MILLIS));
        }
        messageService.send(simulatorPlayer.getPlayer(), LinesPayload.CHANNEL, new LinesPayload(lines));
    }

}
