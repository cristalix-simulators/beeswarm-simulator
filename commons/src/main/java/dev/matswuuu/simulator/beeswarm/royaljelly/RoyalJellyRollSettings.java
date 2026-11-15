package dev.matswuuu.simulator.beeswarm.royaljelly;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.rare.Rarity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class RoyalJellyRollSettings {

    /**
     * Rolling stops once the bee's rarity is at least this one; {@code null} spends every jelly.
     */
    @SerializedName("requiredRarity")
    private Rarity requiredRarity;

}
