package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.element.menu.AbstractMenu;
import lombok.Getter;

public class HiveSlotMenu extends AbstractMenu {

    @Getter
    private int slotId;
    @Getter
    private Bee occupantBee;

    public HiveSlotMenu() {
        setHeader("Hive Slot");
    }

    public void setSlot(int slotId, Bee occupantBee) {
        this.slotId = slotId;
        this.occupantBee = occupantBee;
    }

}
