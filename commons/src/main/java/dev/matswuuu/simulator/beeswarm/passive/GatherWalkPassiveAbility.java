package dev.matswuuu.simulator.beeswarm.passive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;

/**
 * Collects the flower its owner walks on.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class GatherWalkPassiveAbility extends PassiveAbility {

    public static final String TYPE = "gather-walk";

    /**
     * How much is collected from each flower walked on.
     */
    @SerializedName("gatherAmount")
    private BigNumber gatherAmount;

    @Override
    public List<String> getExtraDescription() {
        List<String> description = new ArrayList<>();
        description.add(String.format("Сбор с цветка §a%s", gatherAmount.getFormatted()));
        return description;
    }

}
