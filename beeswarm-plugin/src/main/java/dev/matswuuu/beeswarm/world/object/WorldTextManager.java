package dev.matswuuu.beeswarm.world.object;

import dev.matswuuu.beeswarm.I18NPattern;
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

    private static final String POINT_NAME = "world-text";

    GameWorldService gameWorldService;
    Wada wada;

    private WorldText createWorldText(String key, Location location) {
        return WorldText.builder()
                .text(I18NPattern.WORLD_TEXT_PATTERN.formatted(key))
                .location(location)
                .scale(2)
                .lookAtPlayerX(false)
                .lookAtPlayerY(false)
                .build();
    }

    @PostConstruct
    public void createBanners() {
        var worldTextModule = wada.getWorldTextModule();
        var points = gameWorldService.getAllPoints(POINT_NAME).entrySet();

        for (var e : points) {
            var point = e.getKey();
            var v3 = point.getV3();
            var tag = point.getTag().split(" ");

            var location = new Location(
                    e.getValue().getWorld(),
                    v3.getX() + Double.parseDouble(tag[1]),
                    v3.getY() + Double.parseDouble(tag[2]),
                    v3.getZ() + Double.parseDouble(tag[3]),
                    Float.parseFloat(tag[4]),
                    Float.parseFloat(tag[5])
            );
            var worldText = createWorldText(tag[0], location);

            worldTextModule.addTextGlobal(worldText);
        }
    }

}
