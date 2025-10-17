package dev.matswuuu.beeswarm;

import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.sprukkit.mod.util.Location;
import dev.matswuuu.wada.tutorial.TutorialManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.particle.system.ParticleSystem;

public class BeeSwarmUIMod extends AbstractSprukkitMod {

    public BeeSwarmUIMod() {
        super();
        setModNamespace("bss3");
    }

    @Override
    public void onLoad() {
        super.onLoad();
        TutorialManager.init();
        Enginex.getCustomTooltip().setEnableCustomTooltip(true);
    }

}
