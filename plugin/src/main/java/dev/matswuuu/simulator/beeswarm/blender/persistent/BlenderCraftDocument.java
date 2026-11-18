package dev.matswuuu.simulator.beeswarm.blender.persistent;

import dev.matswuuu.simulator.beeswarm.blender.BlenderCraft;
import dev.matswuuu.simulator.game.BigNumberDocument;
import lombok.Data;

/**
 * A saved {@link BlenderCraft}. Only the online crafting time banked so far is kept, so the craft
 * does not progress while the player is offline.
 */
@Data
public class BlenderCraftDocument {

    private String itemName;
    private BigNumberDocument quantity;
    private long craftDurationMillis;
    private long progressMillis;

    /**
     * Banks the time of a running clock without stopping it, as a periodic save happens while the
     * player is online.
     */
    public static BlenderCraftDocument from(BlenderCraft craft) {
        BlenderCraftDocument document = new BlenderCraftDocument();
        document.setItemName(craft.getItemName());
        document.setQuantity(BigNumberDocument.from(craft.getQuantity()));
        document.setCraftDurationMillis(craft.getCraftDurationMillis());
        document.setProgressMillis(craft.getElapsedMillis(System.currentTimeMillis()));
        return document;
    }

    /**
     * @return a paused craft, resumed once the player joins
     */
    public static BlenderCraft to(BlenderCraftDocument document) {
        return new BlenderCraft(
                document.getItemName(),
                BigNumberDocument.to(document.getQuantity()),
                document.getCraftDurationMillis(),
                document.getProgressMillis()
        );
    }

}
