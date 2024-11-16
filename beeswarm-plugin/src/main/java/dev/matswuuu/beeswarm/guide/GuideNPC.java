package dev.matswuuu.beeswarm.guide;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Location;
import ru.cristalix.wada.module.marker.WorldMarker;
import ru.cristalix.wada.module.npc.Npc;
import ru.cristalix.wada.module.patharrows.PathArrow;

import java.util.*;

@Setter(value = AccessLevel.PACKAGE)
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class GuideNPC {

    NavigableMap<Integer, Location> pathLocations = new TreeMap<>();
    String name;
    /**
     * Index в листе = index ветки гада.
     * Значение - количество сообщений в диалоге - 1
     */
    List<Integer> dialogue;

    @NonFinal
    Npc npcEntity;
    @NonFinal
    WorldMarker marker;
    @NonFinal
    List<PathArrow> arrows;

    public void addPathLocation(int index, Location location) {
        pathLocations.put(index, location);
    }

}
