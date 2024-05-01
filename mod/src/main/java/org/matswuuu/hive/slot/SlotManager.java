package org.matswuuu.hive.slot;

import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.entity.EntityManager;
import org.matswuuu.hive.slot.screen.BeeSlot;
import org.matswuuu.hive.slot.screen.EmptySlot;
import org.matswuuu.inventory.InventoryItem;
import org.matswuuu.inventory.InventoryManager;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SlotManager {

    List<Slot> slots = new ArrayList<>();
    EntityManager entityManager;
    InventoryManager inventoryManager;

    public SlotManager(EntityManager entityManager, InventoryManager inventoryManager) {
        this.entityManager = entityManager;
        this.inventoryManager = inventoryManager;

        ModTransfer.registerChannel("bss:create_slot", this::createSlot);
        ModTransfer.registerChannel("bss:create_slots", this::createSlots);
        ModTransfer.registerChannel("bss:update_slot", this::updateSlot);
        ModTransfer.registerChannel("bss:open_slot", this::openSlot);
        ModTransfer.registerChannel("bss:open_empty_slot", this::openEmptySlot);
    }

    public Slot getSlot(int index) {
        return slots.get(index);
    }

    private void createSlot(ModTransfer data) {
        val worldName = "start";
        val texture = data.readItem();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();
        val yaw = data.readInt();

        val slot = new Slot(worldName, texture, x, y, z, yaw);

        entityManager.addEntity(slot);
        slots.add(slot);
    }

    private void createSlots(ModTransfer data) {
        while (data.isReadable())
            createSlot(data);
    }

    private void updateSlot(ModTransfer data) {
        val index = data.readInt();
        val texture = data.readItem();

        slots.get(index).setTexture(texture);
    }

    public void openSlot(ModTransfer data) {
        val index = data.readInt();
        val rarity = data.readString();
        val name = data.readString();
        val localizedName = data.readString();
        val damage = data.readInt();
        val gather = data.readInt();
        val production = data.readInt();
        val level = data.readInt();
        val bond = data.readLong();
        val nextBond = data.readLong();
        val gifted = data.readBoolean();

        val description = new LinkedHashMap<String, Object>(){{
            put("Урон §c", damage);
            put("Добыча §c", gather);
            put("Конвертация §c", production);
            put("Одарённая §c", (gifted ? "да" : "нет"));
        }};

        new BeeSlot(inventoryManager, index, rarity, name, localizedName, level, bond, nextBond, description).open();
    }

    public void openEmptySlot(ModTransfer data) {
        val index = data.readInt();

        new EmptySlot(inventoryManager, index, "NONE").open();
    }

}
