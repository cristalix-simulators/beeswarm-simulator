package dev.matswuuu.simulator.beeswarm.egg;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.NumberUtils;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class RandomBeeEgg extends BeeEgg {

    public static final String TYPE = "random-bee-egg";

    @SerializedName("beeProbabilities")
    private Map<Rarity, Double> beeProbabilities = new EnumMap<>(Rarity.class);

    @Override
    public List<String> getExtraDescription() {
        List<String> description = super.getExtraDescription();
        for (Map.Entry<Rarity, Double> entry : beeProbabilities.entrySet()) {
            description.add(String.format("%s пчела §a%s%%",
                    entry.getKey().getColoredDisplayName(),
                    NumberUtils.formatPercent(entry.getValue())));
        }
        return description;
    }

}
