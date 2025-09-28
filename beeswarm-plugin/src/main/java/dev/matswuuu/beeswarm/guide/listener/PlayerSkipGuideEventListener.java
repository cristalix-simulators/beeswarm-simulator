package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.BeeSwarmGuideService;
import dev.matswuuu.guide.event.PlayerSkipGuideEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerSkipGuideEventListener
        implements BukkitEventListener<PlayerSkipGuideEvent> {

    BeeSwarmGuideService guideService;

    @Override
    public void onEvent(PlayerSkipGuideEvent event) {
        var player = event.getPlayer();
        guideService.showDefault(player);
    }

}
