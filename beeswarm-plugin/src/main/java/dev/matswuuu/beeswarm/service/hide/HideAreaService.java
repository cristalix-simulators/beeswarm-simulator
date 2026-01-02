package dev.matswuuu.beeswarm.service.hide;

import dev.matswuuu.beeswarm.data.world.hidearea.HideArea;
import dev.matswuuu.sprukkit.game.world.GameWorldService;
import dev.matswuuu.sprukkit.scheduling.annotations.BukkitScheduled;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.stereotype.Service;
import ru.cristalix.core.build.EnumZoneType;
import ru.cristalix.core.build.models.Box;

import java.util.ArrayList;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HideAreaService {

    @Getter
    List<HideArea> areas = new ArrayList<>();
    GameWorldService gameWorldService;

    @BukkitScheduled(fixedRate = 500)
    public void check() {

    }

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
