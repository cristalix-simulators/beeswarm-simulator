package dev.matswuuu.beeswarm;

import dev.matswuuu.beeswarm.util.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.AbstractSprukkitMod;
import dev.matswuuu.wada.tutorial.TutorialManager;
import gg.cristalix.enginex.Enginex;
import lombok.val;

public class BeeSwarmUIMod extends AbstractSprukkitMod {

    public BeeSwarmUIMod() {
        super();
        setModNamespace("bss3");
    }

    @Override
    public void onLoad() {
        super.onLoad();
        TutorialManager.init();
        val customTooltip = Enginex.getCustomTooltip();
        customTooltip.setEnableCustomTooltip(true);
        customTooltip.getText().addFormatter(NumberTextFormatter.numberFormatter(customTooltip.getText()));
    }

}
