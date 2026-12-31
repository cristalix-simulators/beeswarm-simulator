package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedTreatPayload {

    public static final String CHANNEL = "bss:feed-treat";

    @SerializedName("slotId")
    private int slotId;
    @SerializedName("treatName")
    private String treatName;
    @SerializedName("quantity")
    private BigNumber quantity;

}
