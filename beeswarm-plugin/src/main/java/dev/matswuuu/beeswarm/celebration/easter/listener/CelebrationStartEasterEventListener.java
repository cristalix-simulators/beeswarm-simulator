package dev.matswuuu.beeswarm.celebration.easter.listener;

import dev.matswuuu.beeswarm.celebration.easter.CelebrationEasterService;
import dev.matswuuu.beeswarm.celebration.easter.configuration.EasterCelebrationProperties;
import dev.matswuuu.beeswarm.celebration.event.CelebrationStartEvent;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Component;
import ru.cristalix.core.util.UtilV3;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class CelebrationStartEasterEventListener {

    GameWorldService gameWorldService;
    CelebrationEasterService easterService;

    @GenericEventHandler
    public void onEvent(CelebrationStartEvent<EasterCelebrationProperties> event) {
        var points = gameWorldService.getAllPoints("easter-bunny");

        for (var e : points.entrySet()) {
            var point = e.getKey();
            var world = e.getValue().getWorld();
            var location = UtilV3.toLocation(point.getV3(), world).add(0.5, 0, 0.5);
            easterService.spawnBunny(location);
        }
    }

}
