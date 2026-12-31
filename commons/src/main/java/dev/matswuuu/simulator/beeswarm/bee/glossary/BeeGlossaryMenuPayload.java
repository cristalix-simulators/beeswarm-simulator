package dev.matswuuu.simulator.beeswarm.bee.glossary;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.BeeColor;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class BeeGlossaryMenuPayload extends GlossaryMenuPayload {

    public static final String CATEGORY = "bee";
    public static final String REQUEST_BEE_GLOSSARY = "bss:req-gl-bee";
    public static final String RESPONSE_BEE_GLOSSARY = "bss:res-gl-bee";

    @SerializedName("beeObjects")
    private List<BeeObjectData> beeObjects;

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class BeeObjectData extends GlossaryMenuPayload.ObjectData {

        @SerializedName("color")
        private BeeColor color;
        @SerializedName("gatherAmount")
        private BigNumber gatherAmount;
        @SerializedName("conversionAmount")
        private BigNumber conversionAmount;
        @SerializedName("damage")
        private BigNumber damage;
        @SerializedName("abilities")
        private List<AbilityData> abilities;

    }

    @Data
    @NoArgsConstructor
    public static class AbilityData {

        @SerializedName("displayName")
        private String displayName;
        @SerializedName("modelDisplay")
        private ModelDisplay modelDisplay;
        @SerializedName("probability")
        private double probability;
        @SerializedName("spawnCooldownMillis")
        private long spawnCooldownMillis;

    }

}
