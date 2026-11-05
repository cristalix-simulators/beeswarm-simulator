package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeedTreatPayload {

    public static final String CHANNEL = "bss:feed-treat";

    private int slotId;
    private String treatName;
    private BigNumber quantity;

}
