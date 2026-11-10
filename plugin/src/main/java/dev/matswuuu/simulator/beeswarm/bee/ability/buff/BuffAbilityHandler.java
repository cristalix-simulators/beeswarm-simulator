package dev.matswuuu.simulator.beeswarm.bee.ability.buff;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.buff.BuffService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.stat.StatService;
import dev.matswuuu.simulator.stat.config.StatDefinition;
import gg.cristalix.wada.Wada;
import gg.cristalix.wada.component.particle.data.shape.ParticleShape;
import lombok.extern.slf4j.Slf4j;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Gives the owner the buff of the ability, named after it, through {@link BuffService}: collecting
 * it again while the buff lasts adds a stack and restarts the duration. A stat missing from
 * {@code stat.yml} is skipped. A buff burst plays on the owner, seen by them only.
 */
@Slf4j
public class BuffAbilityHandler implements BeeAbilityHandler<BuffAbility> {

    private final StatService statService;
    private final BuffService buffService;

    public BuffAbilityHandler(StatService statService, BuffService buffService) {
        this.statService = statService;
        this.buffService = buffService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<BuffAbility> token) {
        BuffAbility ability = token.getAbility();
        List<Stat> stackStats = ability.getStats().entrySet().stream()
                .map(e -> {
                    Stat stat = statService.requireStatDefinition(e.getKey()).createStat();
                    stat.setValue(e.getValue());
                    return stat;
                })
                .toList();
        buffService.apply(
                simulatorPlayer,
                ability.getName(),
                ability.getDisplayName(),
                ability.getBuffTextureDisplay(),
                stackStats,
                ability.getDuration(),
                ability.getMaxStacks()
        );
    }

}
