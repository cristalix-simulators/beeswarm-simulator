package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyRollSettings;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

/**
 * Request and response for the royal jelly modal preview: the chance of every rarity the bee can
 * end up with after spending up to {@code quantity} jellies with the given settings.
 */
@Data
@NoArgsConstructor
public class RoyalJellyPreviewPayload {

    public static final String REQUEST_CHANNEL = "bss:req-rj-prev";
    public static final String RESPONSE_CHANNEL = "bss:res-rj-prev";

    // Request
    @SerializedName("slotId")
    private int slotId;
    @SerializedName("jellyName")
    private String jellyName;
    @SerializedName("quantity")
    private BigNumber quantity;
    @SerializedName("settings")
    private RoyalJellyRollSettings settings;

    // Response
    /**
     * Chance of the final bee being of each rarity, within [0, 1].
     */
    @SerializedName("probabilities")
    private Map<Rarity, Double> probabilities;
    /**
     * Expected number of jellies spent.
     */
    @SerializedName("expectedSpent")
    private double expectedSpent;

    public RoyalJellyPreviewPayload(int slotId, String jellyName, BigNumber quantity, RoyalJellyRollSettings settings) {
        this.slotId = slotId;
        this.jellyName = jellyName;
        this.quantity = quantity;
        this.settings = settings;
    }

}
