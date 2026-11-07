package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ClickHiveSlotPayload {

    public static final String CHANNEL = "bss:click-hive-slot";

    @SerializedName("slotId")
    private int slotId;

}
