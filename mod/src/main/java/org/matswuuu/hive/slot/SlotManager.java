package org.matswuuu.hive.slot;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.slot.screen.BeeSlot;
import org.matswuuu.hive.slot.screen.EmptySlot;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.inventory.InventoryManager;
import org.matswuuu.utils.AdvancedModTransfer;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SlotManager implements InitializableManager {

    List<Slot> slots = new ArrayList<>();
    EntityManager entityManager;
    InventoryManager inventoryManager;

    @Override
    public void initialize() {
        AdvancedModTransfer.registerChannel("bss:create_slot", this::createSlot);
        AdvancedModTransfer.registerChannel("bss:create_slots", this::createSlots);
        AdvancedModTransfer.registerChannel("bss:update_slot", this::updateSlot);
        AdvancedModTransfer.registerChannel("bss:open_slot", this::openSlot);
        AdvancedModTransfer.registerChannel("bss:open_empty_slot", this::openEmptySlot); 
    }

    public Slot getSlot(int index) {
        return slots.get(index);
    }

    private void createSlot(AdvancedModTransfer data) {
        val worldName = "start";
        val texture = data.readItem();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();
        val yaw = data.readFloat();

        val slot = new Slot(worldName, texture, x, y, z, yaw);

        entityManager.addEntity(slot);
        slots.add(slot);
    }

    private void createSlots(AdvancedModTransfer data) {
        while (data.isReadable())
            createSlot(data);
    }

    private void updateSlot(AdvancedModTransfer data) {
        val index = data.readInt();
        val texture = data.readItem();

        slots.get(index).setTexture(texture);
    }

    public void openSlot(AdvancedModTransfer data) {
        val index = data.readInt();
        val rarity = data.readString();
        val item = data.readItem();
        val localizedName = data.readString();
        val damage = data.readInt();
        val gather = data.readInt();
        val production = data.readInt();
        val level = data.readInt();
        val bond = data.readLong();
        val nextBond = data.readLong();
        val gifted = data.readBoolean();

        val description = new LinkedHashMap<String, Object>(){{
            put("beeswarm.bee.damage", damage);
            put("beeswarm.bee.productionamount", gather);
            put("beeswarm.bee.gatheramount", production);
            put("beeswarm.bee.gifted", (gifted ? "beeswarm.util.yes" : "beeswarm.util.no"));
        }};

        new BeeSlot(inventoryManager, index, rarity, item, localizedName, level, bond, nextBond, description).open();
    }

    public void openEmptySlot(AdvancedModTransfer data) {
        val index = data.readInt();

        new EmptySlot(inventoryManager, index, "NONE").open();
    }

}
