package org.matswuuu.hive.slot;

import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.math.Vec3d;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.hive.slot.screen.BeeSlot;
import org.matswuuu.hive.slot.screen.EmptySlot;
import org.matswuuu.inventory.InventoryManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SlotManager {
    List<Slot> slots = new ArrayList<>();
    EmptySlot emptySlot;
    BeeSlot beeSlot;

    public SlotManager(InventoryManager inventoryManager) {
        emptySlot = new EmptySlot(inventoryManager);
        beeSlot = new BeeSlot(inventoryManager);

        ModTransfer.registerChannel("bss:create_slot", this::createSlot);
        ModTransfer.registerChannel("bss:create_slots", this::createSlots);
        ModTransfer.registerChannel("bss:update_slot", this::updateSlot);
        ModTransfer.registerChannel("bss:open_slot", this::emptySlot);
        ModTransfer.registerChannel("bss:open_empty_slot", this::emptySlot);
    }

    private void createSlot(ModTransfer data) {
        val worldName = "start";
        val texture = data.readItem();
        val x = data.readDouble();
        val y = data.readDouble();
        val z = data.readDouble();
        val yaw = data.readInt();

        val slot = new Slot(worldName, texture, x, y, z, yaw);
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
        val name = data.readString();
        val text = new String[]{
                "§7Урон: §c" + data.readInt(),
                "§7Добыча: §c" + data.readInt(),
                "§7Конвертация: §c" + data.readInt(),
                "§7Уровень: §c" + data.readInt(),
                "§7Насыщенность: \n§c" + data.readLong(),
                "§7Одарённая: §c" + (data.readBoolean() ? "да" : "нет")
        };

        // todo: replace link
        val rl = ResourceLocation.of("textures/test_ui/image0.png");

        beeSlot.open(index, rl, text);
    }

    public void emptySlot(ModTransfer data) {
        emptySlot.open(data.readInt());
    }
}
