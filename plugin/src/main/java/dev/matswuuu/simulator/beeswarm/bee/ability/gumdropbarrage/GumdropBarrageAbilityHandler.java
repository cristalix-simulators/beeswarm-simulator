package dev.matswuuu.simulator.beeswarm.bee.ability.gumdropbarrage;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import org.bukkit.entity.Player;

/**
 * Drops the barrage's gumdrops through {@link GooService} around the owner, on the field they stand on.
 * Collecting the token off a field does nothing.
 */
public class GumdropBarrageAbilityHandler implements BeeAbilityHandler<GumdropBarrageAbility> {

    private final FieldService fieldService;
    private final GooService gooService;

    public GumdropBarrageAbilityHandler(FieldService fieldService, GooService gooService) {
        this.fieldService = fieldService;
        this.gooService = gooService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<GumdropBarrageAbility> token) {
        Player player = simulatorPlayer.getPlayer();
        if (player == null) return;

        fieldService.getFieldAt(player.getLocation())
                .ifPresent(field -> gooService.drop(simulatorPlayer, field, token.getAbility()));
    }

}
