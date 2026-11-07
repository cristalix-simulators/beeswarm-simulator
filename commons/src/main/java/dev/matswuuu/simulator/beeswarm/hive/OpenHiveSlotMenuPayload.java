package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenHiveSlotMenuPayload {

    public static final String CHANNEL = "bss:op-hive-slot";

    @SerializedName("slotId")
    private int slotId;
    @SerializedName("occupantBee")
    private Bee occupantBee;
    @SerializedName("nextLevelXp")
    private BigNumber nextLevelXp;

}
