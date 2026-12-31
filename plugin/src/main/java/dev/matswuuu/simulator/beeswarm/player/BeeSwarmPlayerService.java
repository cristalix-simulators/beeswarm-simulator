package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.donate.DonateService;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.player.config.PlayerConfig;

public class BeeSwarmPlayerService extends SimulatorPlayerService<BeeSwarmPlayer> {

    public BeeSwarmPlayerService(DonateService donateService,
                                 ConfigSupplier<PlayerConfig> playerConfig) {
        super(donateService, playerConfig);
    }

}
