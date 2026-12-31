package dev.matswuuu.simulator.beeswarm.passive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.flower.pattern.CollectPattern;
import dev.matswuuu.simulator.util.TimeUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Leaves goo on the flowers its owner walks on.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GooTrailPassiveAbility extends PassiveAbility {

    public static final String TYPE = "goo-trail";

    /**
     * The blocks goo is left on, relative to the block the owner stands in.
     */
    @SerializedName("collectPattern")
    private CollectPattern collectPattern;
    /**
     * How long the goo stays on a flower.
     */
    @SerializedName("lifetime")
    private Duration lifetime;

    @Override
    public List<String> getExtraDescription() {
        List<String> description = new ArrayList<>();
        description.add(String.format("Цветков за шаг §a%d", collectPattern.getBlockOffsets().size()));
        description.add(String.format("Слизь держится §a%s", TimeUtils.formatDuration(lifetime)));
        return description;
    }

}
