package dev.matswuuu.simulator.beeswarm.sprout.glossary;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardData;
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

    @SerializedName("sproutObjects")
    private List<SproutObjectData> sproutObjects;
    @SerializedName("fields")
    private Map<String, FieldData> fields;

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class SproutObjectData extends GlossaryMenuPayload.ObjectData {

        @SerializedName("spawnProbability")
        private double spawnProbability;
        @SerializedName("lifetimeMillis")
        private long lifetimeMillis;
        @SerializedName("health")
        private BigNumberRange health;
        @SerializedName("rewards")
        private Set<GlossaryRewardData> rewards;
        @SerializedName("fieldRewards")
        private Map<String, Set<GlossaryRewardData>> fieldRewards;

    }

    @Data
    @NoArgsConstructor
    public static class FieldData {

        @SerializedName("displayName")
        private String displayName;
        @SerializedName("display")
        private Display display;

    }

}
