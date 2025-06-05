package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.event.entity.EntityMoveEvent;
import dev.matswuuu.beeswarm.mod.bee.ClientBeeEntityController;

import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.Enginex;

@Component
@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntityMoveBeeEventListener implements EventListener<EntityMoveEvent> {

    ClientBeeEntityController beeEntityController;

    @Override
    public Class<EntityMoveEvent> getEventClass() {
        return EntityMoveEvent.class;
    }

    @Override
    public void onEvent(EntityMoveEvent event) {
        val entity = event.getEntity();
        if (!(entity instanceof ClientBee)) return;

        val bee = (ClientBee) entity;
        val player = Enginex.getPlayer();
        if (player == null) return;
        val playerId = player.getUniqueID();
        beeEntityController.move(playerId, bee.getIndex(), bee);
    }

}
