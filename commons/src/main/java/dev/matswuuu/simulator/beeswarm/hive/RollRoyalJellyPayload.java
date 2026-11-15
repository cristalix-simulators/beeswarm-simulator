package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.royaljelly.RoyalJellyRollSettings;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Sent by the client to spend royal jelly on the bee in a hive slot.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RollRoyalJellyPayload {

    public static final String CHANNEL = "bss:roll-jelly";

    @SerializedName("slotId")
    private int slotId;
    @SerializedName("jellyName")
    private String jellyName;
    /**
     * The maximum number of jellies to spend.
     */
    @SerializedName("quantity")
    private BigNumber quantity;
    @SerializedName("settings")
    private RoyalJellyRollSettings settings;

}
