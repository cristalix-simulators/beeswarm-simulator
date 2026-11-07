package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TreatPreviewPayload {

    public static final String REQUEST_CHANNEL = "bss:req-treat-prev";
    public static final String RESPONSE_CHANNEL = "bss:res-treat-prev";

    // Request
    @SerializedName("slotId")
    private int slotId;
    @SerializedName("treatName")
    private String treatName;
    @SerializedName("quantity")
    private BigNumber quantity;

    // Response
    @SerializedName("xp")
    private BigNumber xp;
    @SerializedName("newXp")
    private BigNumber newXp;
    @SerializedName("level")
    private int level;
    @SerializedName("newLevel")
    private int newLevel;

    public TreatPreviewPayload(int slotId, String treatName, BigNumber quantity) {
        this.slotId = slotId;
        this.treatName = treatName;
        this.quantity = quantity;
    }

}
