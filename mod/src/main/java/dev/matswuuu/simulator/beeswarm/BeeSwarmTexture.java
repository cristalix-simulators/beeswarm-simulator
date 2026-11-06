package dev.matswuuu.simulator.beeswarm;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.experimental.UtilityClass;

import static dev.matswuuu.simulator.SimulatorTexture.BASE;
import static dev.matswuuu.simulator.SimulatorTexture.register;

@UtilityClass
public class BeeSwarmTexture {

    public final ResourceLocation INVENTORY_HIVE_ITEMS = register(BASE + "menu/menu_egg.png");
    public final ResourceLocation INVENTORY_EQUIPMENT = register(BASE + "menu/menu_equipment.png");

}
