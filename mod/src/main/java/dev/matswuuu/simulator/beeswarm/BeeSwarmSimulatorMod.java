package dev.matswuuu.simulator.beeswarm;

import dev.matswuuu.simulator.SimulatorMod;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.beeswarm.equipment.apparel.Apparel;
import dev.matswuuu.simulator.beeswarm.equipment.tool.Tool;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotData;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotManager;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlotMenuManager;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.visual.VisualObjectService;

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
        GameObject.REGISTRY.registerSubtype(SpecificBeeEgg.TYPE, SpecificBeeEgg.class);
        GameObject.REGISTRY.registerSubtype(RandomBeeEgg.TYPE, RandomBeeEgg.class);

        HiveSlotManager hiveSlotManager = registerBean(new HiveSlotManager());
        registerBean(new HiveSlotMenuManager());

        VisualObjectService visualObjectService = getBean(VisualObjectService.class);
        visualObjectService.registerVisualType(HiveSlotData.TYPE, HiveSlotData.class);
        visualObjectService.registerManager(hiveSlotManager);
    }

}
