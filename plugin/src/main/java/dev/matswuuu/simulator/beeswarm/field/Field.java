package dev.matswuuu.simulator.beeswarm.field;

import dev.matswuuu.simulator.beeswarm.flower.Flower;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import dev.matswuuu.world.zone.WorldZone;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import lombok.Builder;
import lombok.Data;

import java.util.Map;

@Builder
@Data
public class Field {

    private final String name;
    private final String displayName;
    private final TextureDisplay textureDisplay;
    private final WorldZone zone;
    /**
     * key = bukkit block key
     */
    private final Long2ObjectMap<Flower> flowers;

}
