package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import gg.cristalix.enginex.Enginex;

public class BeeSwarmUIMod extends AbstractSprukkitMod {

    public BeeSwarmUIMod() {
        super();
        setModNamespace("bss3");
    }

    @Override
    public void onLoad() {
        super.onLoad();
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
    }

}
