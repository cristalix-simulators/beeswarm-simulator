package dev.matswuuu.beeswarm.item.eqipable.tool;

import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import org.springframework.stereotype.Component;

@Component
public class PlayerEquipToolListener {

    @GenericEventHandler
    public void onEvent(StativeEquippedEvent<Tool> event) {
        var inventory = event.getPlayer().getInventory();
        var itemStack = event.getStative().getItemStack();
        for (int i = 0; i < 9; i++) {
            inventory.setItem(i, itemStack);
        }
    }

}
