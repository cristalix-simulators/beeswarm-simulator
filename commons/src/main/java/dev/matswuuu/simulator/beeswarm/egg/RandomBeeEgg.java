package dev.matswuuu.simulator.beeswarm.egg;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.rare.Rarity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.EnumMap;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class RandomBeeEgg extends BeeEgg {

    public static final String TYPE = "random-bee-egg";

    @SerializedName("beeProbabilities")
    private Map<Rarity, Double> beeProbabilities = new EnumMap<>(Rarity.class);

}
