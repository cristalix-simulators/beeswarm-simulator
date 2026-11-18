package dev.matswuuu.simulator.beeswarm.blender;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * The player's running blender craft, as it stood when {@link OpenBlenderMenuPayload} was sent.
 *
 * <p>Items are crafted one after another, each taking {@link #craftDurationMillis}. The client
 * advances the progress itself from {@link #elapsedMillis}, so it never compares clocks with the
 * server.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class BlenderCraftData {

    /**
     * The name of the item being crafted.
     */
    @SerializedName("itemName")
    private String itemName;
    /**
     * The item being crafted, for its display.
     */
    @SerializedName("item")
    private GameObject item;
    /**
     * How many items are being crafted, the finished ones not yet claimed included.
     */
    @SerializedName("quantity")
    private BigNumber quantity;
    /**
     * How long crafting one item takes, in milliseconds.
     */
    @SerializedName("craftDurationMillis")
    private long craftDurationMillis;
    /**
     * The crafting time from the start of the first unclaimed item, in milliseconds. Only time the
     * player spent online counts; the client keeps counting while the menu is open, since the player
     * is online then. Meaningless if {@link #complete}.
     */
    @SerializedName("elapsedMillis")
    private long elapsedMillis;
    /**
     * Whether every item is finished, either by time or by a speedup.
     */
    @SerializedName("complete")
    private boolean complete;
    /**
     * Countable items finishing every unfinished item at once, each carrying its total quantity.
     * Empty if the craft cannot be sped up or is complete. A preview only: the server prices the
     * speedup again when it is confirmed.
     */
    @SerializedName("speedupPrice")
    private List<GameObject> speedupPrice;

}
