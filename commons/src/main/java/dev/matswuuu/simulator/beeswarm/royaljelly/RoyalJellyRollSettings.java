package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.simulator.rare.Rarity;
import lombok.Data;

@Data
public class RoyalJellyRollSettings {

    /**
     * Rolling stops once the bee's rarity is at least this one; {@code null} spends every jelly.
     */
    private Rarity requiredRarity;

}
