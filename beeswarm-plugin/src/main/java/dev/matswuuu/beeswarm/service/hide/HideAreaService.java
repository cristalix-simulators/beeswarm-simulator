package dev.matswuuu.beeswarm.service.hide;

import dev.matswuuu.beeswarm.data.world.hidearea.HideArea;
import dev.matswuuu.sprukkit.library.game.world.GameWorldService;
import dev.matswuuu.sprukkit.library.util.boundingbox.AxisAlignedBB;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.build.EnumZoneType;
import ru.cristalix.core.build.models.Box;
import ru.cristalix.core.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaService {

    @Getter
    List<HideArea> areas = new ArrayList<>();
    GameWorldService gameWorldService;

    @PostConstruct
    public void init() {
        for (var gameWorld : gameWorldService.getGameWorlds().values()) {
            gameWorld.getBuildWorldState().getZones().values().stream()
                    .filter(zone -> zone.getZoneType() == EnumZoneType.BOX &&
                            zone.getTag().contains("hide-area"))
                    .map(zone -> {
                        var box = (Box) zone;
                        return new HideArea(gameWorld.getName(), box.getA(), box.getB());
                    })
                    .forEach(areas::add);
        }
    }

}
