package dev.matswuuu.beeswarm.booster.thx;

import dev.matswuuu.beeswarm.booster.BoosterPacket;
import dev.matswuuu.beeswarm.booster.BoosterStartPacket;

import java.util.UUID;

public class BoosterRewardForInitiator extends BoosterPacket {

    public BoosterRewardForInitiator(UUID playerId, String boosterName) {
        super(playerId, boosterName);
    }

}
