package dev.matswuuu.beeswarm.booster;

import java.util.UUID;

public class BoosterEndPacket extends BoosterPacket {

    public BoosterEndPacket(UUID playerId, String boosterName) {
        super(playerId, boosterName);
    }

}
