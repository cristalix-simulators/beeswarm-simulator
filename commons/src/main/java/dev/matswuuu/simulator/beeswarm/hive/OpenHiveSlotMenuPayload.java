package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenHiveSlotMenuPayload {

    public static final String CHANNEL = "bss:op-hive-slot";

    private int slotId;
    private Bee occupantBee;

}
