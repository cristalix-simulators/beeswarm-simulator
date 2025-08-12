package dev.matswuuu.beeswarm.entity.mob.rogueviciousbee.payload;

import dev.matswuuu.sprukkit.message.annotations.JsonPayload;
import lombok.Value;
import org.bukkit.util.Vector;

import java.util.Collection;
import java.util.Map;

@JsonPayload
@Value
public class SpikesSpawnPayload {

    Map<String, Collection<Spike>> spikes;

    @Value
    public static class Spike {

        double[] pos;
        long spawnDelay;
        long lifetime;

        public Spike(Vector pos, long spawnDelay, long lifetime) {
            this.pos = new double[]{pos.getX(), pos.getY(), pos.getZ()};
            this.spawnDelay = spawnDelay;
            this.lifetime = lifetime;
        }

    }

}
