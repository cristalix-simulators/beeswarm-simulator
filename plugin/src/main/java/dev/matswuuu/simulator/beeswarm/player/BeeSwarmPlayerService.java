package dev.matswuuu.simulator.beeswarm.player;

import dev.matswuuu.config.ConfigSupplier;
import dev.matswuuu.simulator.donate.DonateService;
import dev.matswuuu.simulator.player.SimulatorPlayerService;
import dev.matswuuu.simulator.player.config.PlayerConfig;

/**
 * The player service Beeswarm registers with the platform. A bare {@code new} with the two
 * arguments the base class needs: everything else - items, resources, the inventory - is already
 * implemented there.
 *
 * <p>This is the one {@code getPlayer*} override that runs <em>before</em> {@code registerBeans()},
 * so its constructor may not reach for anything the game builds. Both arguments are platform
 * services the base class has already created by the time it asks.
 */
public class BeeSwarmPlayerService extends SimulatorPlayerService<BeeSwarmPlayer> {

    public BeeSwarmPlayerService(DonateService donateService,
                                 ConfigSupplier<PlayerConfig> playerConfig) {
        super(donateService, playerConfig);
    }

}
