package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Pays to finish every unfinished item of the running craft at once.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderSpeedupPayload {

    public static final String CHANNEL = "bss:blender-speedup";

    /**
     * The item of the craft the client saw, so a stale menu cannot speed up another craft.
     */
    @SerializedName("itemName")
    private String itemName;

}
