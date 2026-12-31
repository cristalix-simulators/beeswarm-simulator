package dev.matswuuu.simulator.beeswarm.swarm;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayerSettings;
import dev.matswuuu.simulator.settings.UpdateSettingsHandler;

/**
 * Resends the swarm when the owner hides or shows their bees, so the client's drawing follows the
 * setting on the next payload instead of the next roster change.
 */
public class BeeSwarmSettingsHandler implements UpdateSettingsHandler<BeeSwarmPlayer, BeeSwarmPlayerSettings> {

    private final BeeSwarmService beeSwarmService;

    public BeeSwarmSettingsHandler(BeeSwarmService beeSwarmService) {
        this.beeSwarmService = beeSwarmService;
    }

    @Override
    public boolean shouldUpdate(BeeSwarmPlayer simulatorPlayer,
                                BeeSwarmPlayerSettings oldSettings,
                                BeeSwarmPlayerSettings currentSettings) {
        return oldSettings.isHideBees() != currentSettings.isHideBees();
    }

    @Override
    public void onUpdate(BeeSwarmPlayer simulatorPlayer, BeeSwarmPlayerSettings settings) {
        beeSwarmService.onSettingsChanged(simulatorPlayer, settings.isHideBees());
    }

}
