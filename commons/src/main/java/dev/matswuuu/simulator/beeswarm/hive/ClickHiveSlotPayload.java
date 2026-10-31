package dev.matswuuu.simulator.beeswarm.hive;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClickHiveSlotPayload {

    public static final String CHANNEL = "bss:click-hive-slot";

    private int slotId;

}
