package dev.matswuuu.beeswarm.entity.mob.enemy.area.event.rogueviciousbee;

import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.util.math.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SpikeArea {

    List<V3> area;

    public SpikeArea(V3 pos1, V3 pos2) {
        this.area = Utils.getOutVolume(pos1, pos2);
    }

    public V3 getRandomPoint() {
        val random = new Random();
        return area.get(random.nextInt(area.size()));
    }

    public List<V3> getRandomPoints() {
        val points = new ArrayList<V3>();
        for (int i = 0; i < 20; i++)
            points.add(getRandomPoint());

        return points;
    }

}
