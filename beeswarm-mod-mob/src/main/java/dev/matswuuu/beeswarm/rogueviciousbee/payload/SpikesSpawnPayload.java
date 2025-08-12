package dev.matswuuu.beeswarm.rogueviciousbee.payload;

import gg.cristalix.enginex.math.V3;
import lombok.Value;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

@Value
public class SpikesSpawnPayload {

    Map<String, Collection<Spike>> spikes;

    @Value
    public static class Spike {

        double[] pos;
        long spawnDelay;
        long lifetime;

        public V3 getPos() {
            return new V3(pos[0], pos[1], pos[2]);
        }

        public long getSpawnTime() {
            return System.currentTimeMillis() + spawnDelay;
        }

        public long getRemoveTime() {
            return getSpawnTime() + lifetime;
        }

    }

}
