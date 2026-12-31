package dev.matswuuu.simulator.beeswarm.equipment.tool;

import dev.matswuuu.simulator.beeswarm.equipment.listener.EquipmentListener;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

/**
 * Fills every hotbar slot with the item of the equipped tool, so the player holds it whichever slot
 * is selected, and empties the hotbar when the tool is taken off.
 */
public class ToolEquipmentListener implements EquipmentListener<Tool> {

    private static final int HOTBAR_SIZE = 9;

    @Override
    public void onEquip(BeeSwarmPlayer simulatorPlayer, Tool tool) {
        Player player = simulatorPlayer.getPlayer();
        Display display = tool.getDisplay();
        if (!(display instanceof ItemDisplay itemDisplay)) {
            return;
        }
        ItemStack item = itemDisplay.getItem();

        PlayerInventory inventory = player.getInventory();
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            inventory.setItem(slot, item.clone());
        }
    }

    @Override
    public void onUnequip(BeeSwarmPlayer simulatorPlayer, Tool tool) {
        PlayerInventory inventory = simulatorPlayer.getPlayer().getInventory();
        for (int slot = 0; slot < HOTBAR_SIZE; slot++) {
            inventory.setItem(slot, null);
        }
    }

}
