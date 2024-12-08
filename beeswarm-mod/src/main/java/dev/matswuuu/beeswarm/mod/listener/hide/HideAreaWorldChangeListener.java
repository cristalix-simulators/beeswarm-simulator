package dev.matswuuu.beeswarm.mod.listener.hide;

import dev.matswuuu.beeswarm.mod.event.world.WorldChangeEvent;
import dev.matswuuu.beeswarm.mod.service.hide.HideService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventListener;
import dev.xdark.clientapi.event.render.EntityRender;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaWorldChangeListener implements EventListener<WorldChangeEvent> {

    @AutowiredBean
    HideService hideService;

    @Override
    public Class<WorldChangeEvent> getEventClass() {
        return WorldChangeEvent.class;
    }

    @Override
    public void onEvent(WorldChangeEvent event) {
        hideService.getHidden().clear();
    }

}
