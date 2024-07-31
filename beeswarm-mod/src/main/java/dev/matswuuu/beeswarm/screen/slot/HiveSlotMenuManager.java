package dev.matswuuu.beeswarm.screen.slot;

import dev.matswuuu.beeswarm.item.InventoryItem;
import dev.matswuuu.beeswarm.item.ItemManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotMenuManager implements Manager {

    ItemManager itemManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:open_empty_slot",
                EmptySlotScreen.class, this::openEmptyScreen);
        modTransferManager.registerChannel("bss:open_slot",
                HiveSlotScreen.class, this::openBeeScreen);
    }

    private void openEmptyScreen(EmptySlotScreen screen) {
        val items = itemManager.getItems(InventoryItem.Type.EGG);
        screen.open(items);
    }

    private void openBeeScreen(HiveSlotScreen screen) {
        val items = itemManager.getItems(InventoryItem.Type.EGG,
                InventoryItem.Type.JELLY, InventoryItem.Type.TREAT);
        screen.open(items);
    }

}
