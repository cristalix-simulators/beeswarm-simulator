package dev.matswuuu.simulator.beeswarm.bee.ability.glob;

import dev.matswuuu.simulator.beeswarm.bee.ability.AbilityToken;
import dev.matswuuu.simulator.beeswarm.bee.ability.BeeAbilityHandler;
import dev.matswuuu.simulator.beeswarm.field.FieldService;
import dev.matswuuu.simulator.beeswarm.flower.state.goo.GooService;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import gg.cristalix.wada.component.particle.data.preset.WadaParticle;
import org.bukkit.Location;

/**
 * Spawns a goo blob through {@link GooService} around the flower nearest to the token, on the field
 * the token lies on. Collecting the token off a field does nothing.
 */
public class GlobAbilityHandler implements BeeAbilityHandler<GlobAbility> {

    private final FieldService fieldService;
    private final GooService gooService;

    public GlobAbilityHandler(FieldService fieldService, GooService gooService) {
        this.fieldService = fieldService;
        this.gooService = gooService;
    }

    @Override
    public void onCollect(BeeSwarmPlayer simulatorPlayer, AbilityToken<GlobAbility> token) {
        GlobAbility ability = token.getAbility();
        Location location = token.getLocation();
        fieldService.getFieldAt(location).ifPresent(field -> gooService.spawnBlob(simulatorPlayer, field, location,
                ability.getBlobRadius(), ability.getGooDuration(), WadaParticle.valueOf(ability.getSplashParticle())));
    }

}
