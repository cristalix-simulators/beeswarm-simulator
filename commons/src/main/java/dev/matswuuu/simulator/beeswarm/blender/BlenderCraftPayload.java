package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Starts crafting {@link #quantity} items of the recipe for {@link #itemName}.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderCraftPayload {

    public static final String CHANNEL = "bss:blender-craft";

    @SerializedName("itemName")
    private String itemName;
    @SerializedName("quantity")
    private BigNumber quantity;

}
