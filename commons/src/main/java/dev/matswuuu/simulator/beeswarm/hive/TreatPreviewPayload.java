package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TreatPreviewPayload {

    public static final String REQUEST_CHANNEL = "bss:req-treat-prev";
    public static final String RESPONSE_CHANNEL = "bss:res-treat-prev";

    // Request
    private int slotId;
    private String treatName;
    private BigNumber quantity;

    // Response
    private BigNumber xp;
    private BigNumber newXp;
    private int level;
    private int newLevel;

    public TreatPreviewPayload(int slotId, String treatName, BigNumber quantity) {
        this.slotId = slotId;
        this.treatName = treatName;
        this.quantity = quantity;
    }

}
