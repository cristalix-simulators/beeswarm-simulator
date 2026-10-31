package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.simulator.beeswarm.egg.RandomBeeEgg;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.rare.Rarity;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

@EqualsAndHashCode(callSuper = true)
@Data
public class RandomBeeEggDefinition extends BeeEggDefinition {

    /**
     * Probability of hatching a bee of each rarity, within [0, 1].
     */
    @NotEmpty
    private Map<@NotNull Rarity, @NotNull @DecimalMin("0.0") @DecimalMax("1.0") Double> beeProbabilities;

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof RandomBeeEgg)) {
            return false;
        }
        return super.supports(object);
    }

}
