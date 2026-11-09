package dev.matswuuu.simulator.beeswarm.mob.glossary;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.glossary.GlossaryRewardData;
import dev.matswuuu.simulator.glossary.GlossaryMenuPayload;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MobGlossaryMenuPayload extends GlossaryMenuPayload {

    public static final String CATEGORY = "mob";
    public static final String REQUEST_MOB_GLOSSARY = "bss:req-gl-mob";
    public static final String RESPONSE_MOB_GLOSSARY = "bss:res-gl-mob";

    @SerializedName("mobObjects")
    private List<MobObjectData> mobObjects;

    @Data
    @NoArgsConstructor
    @EqualsAndHashCode(callSuper = true)
    public static class MobObjectData extends GlossaryMenuPayload.ObjectData {

        @SerializedName("level")
        private int level;
        @SerializedName("maxHealth")
        private BigNumber maxHealth;
        @SerializedName("damage")
        private BigNumber damage;
        @SerializedName("respawnIntervalMillis")
        private long respawnIntervalMillis;
        @SerializedName("rewards")
        private List<GlossaryRewardData> rewards;

    }

}
