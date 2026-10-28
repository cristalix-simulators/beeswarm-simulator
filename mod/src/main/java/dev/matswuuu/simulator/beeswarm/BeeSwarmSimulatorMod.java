package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorMod;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.game.GameObject;

public class BeeSwarmSimulatorMod extends SimulatorMod {

    @Override
    public String getBindCategory() {
        return "BeeSwarm Simulator";
    }

    @Override
    protected void registerBeans() {
        super.registerBeans();
        GameObject.REGISTRY.registerSubtype(Bee.TYPE, Bee.class);
        GameObject.REGISTRY.registerSubtype(Apparel.TYPE, Apparel.class);
        GameObject.REGISTRY.registerSubtype(Tool.TYPE, Tool.class);
    }

}
