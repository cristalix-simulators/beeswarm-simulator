package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import dev.matswuuu.simulator.beeswarm.sproutbean.SproutReward;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.random.BigNumberRange;
import dev.matswuuu.simulator.visual.display.Display;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class SproutGlossaryMenuPayload extends GlossaryMenuPayload {

    public static final String CATEGORY = "sprout";
    public static final String REQUEST_SPROUT_GLOSSARY = "bss:req-gl-sprout";
    public static final String RESPONSE_SPROUT_GLOSSARY = "bss:res-gl-sprout";

    private List<SproutObjectData> sproutObjects;
    private Map<String, FieldData> fields;

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class SproutObjectData extends GlossaryMenuPayload.ObjectData {

        private double spawnProbability;
        private long lifetimeMillis;
        private BigNumberRange health;
        private Set<SproutRewardData> rewards;
        private Map<String, Set<SproutRewardData>> fieldRewards;

    }

    @Data
    @NoArgsConstructor
    public static class SproutRewardData {

        private GameObject item;
        private double probability;
        private BigNumberRange quantity;

    }

    @Data
    @NoArgsConstructor
    public static class FieldData {

        private String displayName;
        private Display display;

    }

}
