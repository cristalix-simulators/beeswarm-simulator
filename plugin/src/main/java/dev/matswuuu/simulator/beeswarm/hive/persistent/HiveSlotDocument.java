package dev.matswuuu.simulator.beeswarm.hive.persistent;

import dev.matswuuu.simulator.beeswarm.bee.persistent.BeeDocument;
import dev.matswuuu.simulator.beeswarm.hive.HiveSlot;
import dev.matswuuu.simulator.game.persistent.GameObjectDocument;
import lombok.Data;

@Data
public class HiveSlotDocument {

    private int slotId;
    private BeeDocument bee;

    public static HiveSlotDocument from(int slotId, HiveSlot slot) {
        HiveSlotDocument document = new HiveSlotDocument();
        document.setSlotId(slotId);
        if (slot.getBee() != null) {
            document.setBee(GameObjectDocument.from(slot.getBee()));
        }
        return document;
    }

    public static HiveSlot to(HiveSlotDocument document) {
        HiveSlot slot = new HiveSlot();
        if (document.getBee() != null) {
            slot.setBee(GameObjectDocument.to(document.getBee()));
        }
        return slot;
    }

}
