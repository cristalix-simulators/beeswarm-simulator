package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Cancels the unfinished items of the running craft, refunding their ingredients; the finished
 * ones stay in the blender to be claimed.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderCancelPayload {

    public static final String CHANNEL = "bss:blender-cancel";

    /**
     * The item of the craft the client saw, so a stale menu cannot cancel another craft.
     */
    @SerializedName("itemName")
    private String itemName;

}
