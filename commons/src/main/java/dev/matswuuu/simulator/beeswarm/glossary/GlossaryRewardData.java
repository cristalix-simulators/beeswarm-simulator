package dev.matswuuu.simulator.beeswarm.glossary;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.random.BigNumberRange;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GlossaryRewardData {

    @SerializedName("item")
    private GameObject item;
    @SerializedName("probability")
    private double probability;
    @SerializedName("quantity")
    private BigNumberRange quantity;

}
