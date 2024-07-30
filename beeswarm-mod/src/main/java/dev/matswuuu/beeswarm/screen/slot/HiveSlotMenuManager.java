package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.slot.HiveSlot;
import dev.matswuuu.beeswarm.screen.inventory.InventoryItem;
import dev.matswuuu.beeswarm.screen.inventory.InventoryManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotMenuManager implements Manager {

    InventoryManager inventoryManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:open_empty_slot",
                EmptySlotScreen.class, this::openEmptyScreen);
        modTransferManager.registerChannel("bss:open_slot",
                BeeSlotScreen.class, this::openBeeScreen);
    }

    private void openEmptyScreen(EmptySlotScreen screen) {
        val items = inventoryManager.getItems(InventoryItem.Type.EGG);
        screen.open(items);
    }

    private void openBeeScreen(BeeSlotScreen screen) {
        val items = inventoryManager.getItems(InventoryItem.Type.EGG,
                InventoryItem.Type.JELLY, InventoryItem.Type.TREAT);
        screen.open(items);
    }

}
