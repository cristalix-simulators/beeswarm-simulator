package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.BeeSwarmGuideService;
import dev.matswuuu.guide.event.PlayerSkipGuideEvent;
import dev.matswuuu.guide.event.PlayerStartGuideStageEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerStartGuideStageEventListener
        implements BukkitEventListener<PlayerStartGuideStageEvent> {

    BeeSwarmGuideService guideService;

    @Override
    public void onEvent(PlayerStartGuideStageEvent event) {
        var player = event.getPlayer();
        guideService.removeDefault(player);
    }

}
