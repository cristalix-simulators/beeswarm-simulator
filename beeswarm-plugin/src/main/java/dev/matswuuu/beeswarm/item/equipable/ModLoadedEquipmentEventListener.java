package dev.matswuuu.beeswarm.item.equipable;

import dev.matswuuu.beeswarm.data.item.equipable.EquipableItem;
import dev.matswuuu.beeswarm.event.BeeSwarmModLoadedEvent;
import dev.matswuuu.beeswarm.event.stat.StativeEquippedEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import org.springframework.stereotype.Component;

@Component
public class ModLoadedEquipmentEventListener
        implements BukkitEventListener<BeeSwarmModLoadedEvent> {

    @Override
    public void onEvent(BeeSwarmModLoadedEvent event) {
        var gamePlayer = event.getGamePlayer();
        var equipment = gamePlayer.getEquipment();
        var items = gamePlayer.getItems();
        for (var itemName : equipment.values()) {
            var item = (EquipableItem) items.get(itemName);
            new StativeEquippedEvent<>(gamePlayer, item).callEvent();
        }
    }

}
