package dev.matswuuu.beeswarm.mod.listener.bee.entity;

import dev.matswuuu.beeswarm.mod.data.entity.bee.ClientBee;
import dev.matswuuu.beeswarm.mod.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@SuppressWarnings("rawtypes")
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class EntitySpawnBeeEventListener implements EventListener<EntitySpawnEvent> {

    @AutowiredBean
    SettingsService settingsService;

    @Override
    public int getPriority() {
        return Integer.MAX_VALUE;
    }

    @Override
    public Class<EntitySpawnEvent> getEventClass() {
        return EntitySpawnEvent.class;
    }

    @Override
    public void onEvent(EntitySpawnEvent event) {
        val entity = event.getEntity();
        if (!(entity instanceof ClientBee)) return;

        val bee = (ClientBee) entity;
        val hide = settingsService.getBoolean("hide-bees");
        if (hide) bee.hide();
        else bee.show();
    }

}
