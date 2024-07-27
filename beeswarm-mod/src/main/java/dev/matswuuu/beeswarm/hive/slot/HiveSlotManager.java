package dev.matswuuu.beeswarm.hive.slot;

import dev.matswuuu.beeswarm.event.entity.EntityDieEvent;
import dev.matswuuu.beeswarm.event.entity.EntitySpawnEvent;
import dev.matswuuu.beeswarm.hive.slot.screen.BeeSlotScreen;
import dev.matswuuu.beeswarm.hive.slot.screen.EmptySlotScreen;
import dev.matswuuu.beeswarm.screen.inventory.InventoryItem;
import dev.matswuuu.beeswarm.screen.inventory.InventoryManager;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.modtransfer.bytebuf.AdvancedByteBuf;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class HiveSlotManager implements Manager {

    List<HiveSlot> hiveSlots = new ArrayList<>();
    InventoryManager inventoryManager;

    @Override
    public void registerChannels(ModTransferManager modTransferManager) {
        modTransferManager.registerChannel("bss:create-slot",
                HiveSlot.class, this::createSlot);
        modTransferManager.registerChannel("bss:open_empty_slot",
                EmptySlotScreen.class, this::openEmptyScreen);
        modTransferManager.registerChannel("bss:open_slot",
                BeeSlotScreen.class, this::openBeeScreen);
    }

    public HiveSlot getHiveSlot(int index) {
        return hiveSlots.get(index);
    }

    private void createSlot(HiveSlot hiveSlot) {
        hiveSlots.stream()
                .filter(v -> v.getMid().equals(hiveSlot.getMid()))
                .findFirst()
                .ifPresent(v -> {
                    hiveSlots.remove(v);
                    new EntityDieEvent(v).call();
                });

        hiveSlots.add(hiveSlot);
        new EntitySpawnEvent(hiveSlot).call();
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
