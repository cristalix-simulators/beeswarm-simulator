package dev.matswuuu.simulator.beeswarm.pollen;

import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.number.BigNumber;

public interface PollenCollectListener {

    void onCollect(BeeSwarmPlayer simulatorPlayer,
                   BigNumber pollen,
                   BigNumber finalPollen,
                   BigNumber honey);

}
