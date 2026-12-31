package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplyEggPayload {

    public static final String CHANNEL = "bss:apply-egg";

    @SerializedName("slotId")
    private int slotId;
    @SerializedName("eggName")
    private String eggName;

}
