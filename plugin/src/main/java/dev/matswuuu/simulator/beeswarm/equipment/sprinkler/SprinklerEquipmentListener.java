package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.beeswarm.equipment.listener.EquipmentListener;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;

/**
 * Removes the player's placed sprinklers when they put on another sprinkler or take theirs off, so
 * a placed sprinkler always works with the stats of the one the player wears.
 */
public class SprinklerEquipmentListener implements EquipmentListener<Sprinkler> {

    private final SprinklerService sprinklerService;

    public SprinklerEquipmentListener(SprinklerService sprinklerService) {
        this.sprinklerService = sprinklerService;
    }

    @Override
    public void onEquip(BeeSwarmPlayer simulatorPlayer, Sprinkler sprinkler) {
        sprinklerService.removeSprinklers(simulatorPlayer);
    }

    @Override
    public void onUnequip(BeeSwarmPlayer simulatorPlayer, Sprinkler sprinkler) {
        sprinklerService.removeSprinklers(simulatorPlayer);
    }

}
