package dev.matswuuu.beeswarm.celebration.easter.listener;

import dev.matswuuu.beeswarm.celebration.easter.CelebrationEasterService;
import dev.matswuuu.beeswarm.celebration.easter.configuration.EasterCelebrationProperties;
import dev.matswuuu.beeswarm.celebration.event.CelebrationEndEvent;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationEndEasterEventListener {

    CelebrationEasterService easterService;

    @GenericEventHandler
    public void onEvent(CelebrationEndEvent<EasterCelebrationProperties> event) {
        easterService.removeBunnies();
    }

}
