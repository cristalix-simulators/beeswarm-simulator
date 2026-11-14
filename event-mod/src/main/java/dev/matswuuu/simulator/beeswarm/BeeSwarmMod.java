package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorMod;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeSpikeData;
import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeSpikeManager;
import dev.matswuuu.simulator.beeswarm.mob.MobManager;
import dev.matswuuu.simulator.beeswarm.swarm.BeeSwarmService;
import dev.matswuuu.simulator.beeswarm.text.ScalingTextService;
import dev.matswuuu.simulator.visual.VisualObjectService;

public class BeeSwarmMod extends SimulatorMod {

    @Override
    public String getBindCategory() {
        return "BeeSwarm Simulator";
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
        registerBean(new BeeSwarmService());
        registerBean(new MobManager());
        registerBean(new ScalingTextService());
        ViciousBeeSpikeManager spikeManager = registerBean(new ViciousBeeSpikeManager());

        VisualObjectService visualObjectService = getBean(VisualObjectService.class);
        visualObjectService.registerVisualType(ViciousBeeSpikeData.TYPE, ViciousBeeSpikeData.class);
        visualObjectService.registerManager(spikeManager);
    }

}
