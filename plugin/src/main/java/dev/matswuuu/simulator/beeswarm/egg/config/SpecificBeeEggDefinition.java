package dev.matswuuu.simulator.beeswarm.egg.config;

import dev.matswuuu.simulator.beeswarm.egg.SpecificBeeEgg;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.rare.Rarity;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEggDefinition extends BeeEggDefinition {

    /**
     * Name of the bee definition hatched from this egg.
     */
    @NotBlank
    private String beeName;
    /**
     * Rarity of the hatched bee, shown on this definition. Generated eggs copy it from the bee; the
     * egg object always takes the bee's current rarity, so a curated definition may omit it.
     */
    private Rarity rarity;

    @Override
    public Rarity getRarity() {
        return rarity;
    }

    @Override
    public boolean supports(GameObject object) {
        if (!(object instanceof SpecificBeeEgg)) {
            return false;
        }
        return super.supports(object);
    }

}
