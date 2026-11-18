package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Claims the finished items of the running craft; the unfinished ones keep crafting.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderClaimPayload {

    public static final String CHANNEL = "bss:blender-claim";

    /**
     * The item of the craft the client saw, so a stale menu cannot claim another craft.
     */
    @SerializedName("itemName")
    private String itemName;

}
