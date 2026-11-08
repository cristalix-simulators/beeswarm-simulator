package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.NumberUtils;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class RandomBeeEggDefinition extends BeeEggDefinition {

    @NotNull
    private Rarity rarity;
    /**
     * Probability of hatching a bee of each rarity, within [0, 1].
     */
    @NotEmpty
    private Map<@NotNull Rarity, @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double> beeProbabilities;

    @Override
    public Rarity getRarity() {
        return rarity;
    }

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof RandomBeeEgg)) {
            return false;
        }
        return super.supports(object);
    }

    @Override
    public List<String> getExtraDescription() {
        List<String> description = new ArrayList<>();
        for (Map.Entry<Rarity, Double> entry : beeProbabilities.entrySet()) {
            description.add(String.format("%s пчела §a%s%%",
                    entry.getKey().getColoredDisplayName(),
                    NumberUtils.formatPercent(entry.getValue())));
        }
        return description;
    }

}
