package dev.matswuuu.beeswarm.listener.construction;

import dev.matswuuu.beeswarm.event.construction.ConstructionCreatedEvent;
import dev.matswuuu.beeswarm.event.construction.ConstructionRemovedEvent;
import dev.matswuuu.beeswarm.service.construction.WorldConstructionService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ConstructionRemovedListener {

    WorldConstructionService constructionService;

    @GenericEventHandler
    public void onEvent(ConstructionRemovedEvent event) {
        constructionService.removeConstruction(event.getConstruction());
    }

}
