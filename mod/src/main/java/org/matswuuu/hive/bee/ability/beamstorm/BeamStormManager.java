package org.matswuuu.hive.bee.ability.beamstorm;

import lombok.val;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.HashSet;

public class BeamStormManager {

    public BeamStormManager() {
        ModTransfer.registerChannel("bss:beamstorm", this::summonBeamStorm);
    }

    private void summonBeamStorm(ModTransfer data) {
//        val blocks = new HashSet<>()
    }

}
