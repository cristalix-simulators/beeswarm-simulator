package dev.matswuuu.beeswarm.listener.tool;

import dev.matswuuu.beeswarm.event.tool.ToolDigEvent;
import dev.matswuuu.beeswarm.service.bee.ability.heartwave.HeartWaveService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class ToolDigHeartEventListener {

    private static final String PATTERN = "HEART";

    HeartWaveService heartWaveService;

    @GenericEventHandler
    public void onEvent(ToolDigEvent event) {
        if (!event.getTool().getPattern().equals(PATTERN)) return;

        var gamePlayer = event.getGamePlayer();
        var mid = gamePlayer.getPlayer().getLocation();
        var size = gamePlayer.getEffects().containsKey("baby-love") ? 4 : 2;

        var blocks = heartWaveService.getLocations(mid, size);
        event.setBlocks(blocks);
    }

}
