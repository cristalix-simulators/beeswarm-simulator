package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Opens the blender menu, or refreshes it after a craft, a speedup or a claim.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OpenBlenderMenuPayload {

    public static final String CHANNEL = "bss:op-blender";

    @SerializedName("recipes")
    private List<BlenderRecipeData> recipes;
    /**
     * The player's own stack of every ingredient and speedup item of {@link #recipes} and
     * {@link #craft}, at zero quantity if they have none.
     */
    @SerializedName("balance")
    private List<GameObject> balance;
    /**
     * The running craft, {@code null} if the blender is free.
     */
    @SerializedName("craft")
    private BlenderCraftData craft;

}
