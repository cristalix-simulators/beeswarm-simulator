package dev.matswuuu.beeswarm.world.object;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.Location;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.wada.Wada;
import ru.cristalix.wada.module.worldtext.WorldText;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class WorldTextManager {

    GameWorldService gameWorldService;
    Wada wada;

    @PostConstruct
    public void createBanners() {
        var worldTextModule = wada.getWorldTextModule();
        var points = gameWorldService.getAllPoints("world-text");

        for (var e : points.entrySet()) {
            var point = e.getKey();
            var v3 = point.getV3();
            var tag = point.getTag().split(" ");

            var location = new Location(e.getValue().getWorld(), v3.getX(), v3.getY(), v3.getZ(),
                    Float.parseFloat(tag[1]), Float.parseFloat(tag[2])).toCenterLocation();
            var worldText = WorldText.builder()
                    .text(I18N.WORLD_TEXT_PATTERN.formatted(tag[0]))
                    .location(location)
                    .scale(2)
                    .lookAtPlayerX(false)
                    .lookAtPlayerY(false)
                    .build();

            worldTextModule.addTextGlobal(worldText);
        }
    }

}
