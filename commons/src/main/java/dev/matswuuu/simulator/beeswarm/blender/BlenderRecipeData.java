package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * One blender recipe as shown in the blender menu, see {@link OpenBlenderMenuPayload}.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderRecipeData {

    /**
     * The name of the crafted item, which also identifies the recipe.
     */
    @SerializedName("itemName")
    private String itemName;
    /**
     * The crafted item, for its display. A countable item carries a quantity of one.
     */
    @SerializedName("item")
    private GameObject item;
    /**
     * How long crafting one item takes, in milliseconds.
     */
    @SerializedName("craftDurationMillis")
    private long craftDurationMillis;
    /**
     * Countable items crafting one item takes, each carrying its required quantity.
     */
    @SerializedName("ingredients")
    private List<GameObject> ingredients;
    /**
     * Countable items paid per {@link #speedupQuantity} items finished instantly, each carrying its
     * quantity. Empty if the recipe cannot be sped up.
     */
    @SerializedName("speedupPrice")
    private List<GameObject> speedupPrice;
    /**
     * How many items one {@link #speedupPrice} finishes instantly.
     */
    @SerializedName("speedupQuantity")
    private BigNumber speedupQuantity;

}
