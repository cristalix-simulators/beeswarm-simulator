package dev.matswuuu.beeswarm.guide.listener;

import dev.matswuuu.beeswarm.guide.BeeSwarmGuideService;
import dev.matswuuu.beeswarm.guide.Guide;
import dev.matswuuu.guide.event.PlayerCompleteGuideStageEvent;
import dev.matswuuu.sprukkit.event.listener.BukkitEventListener;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class PlayerCompleteGuideStageLastEventListener
        implements BukkitEventListener<PlayerCompleteGuideStageEvent> {

    BeeSwarmGuideService guideService;

    @Override
    public void onEvent(PlayerCompleteGuideStageEvent event) {
        var player = event.getPlayer();
        if (event.getStageName().equals(Guide.LAST)) {
            guideService.showDefault(player);
        } else {
            guideService.removeDefault(player);
        }
    }

}
