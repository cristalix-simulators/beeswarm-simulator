package org.matswuuu.hive.slot;

import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.math.Vec3d;
import dev.xdark.clientapi.resource.ResourceLocation;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;
import org.matswuuu.hive.slot.screen.BeeSlot;
import org.matswuuu.hive.slot.screen.EmptySlot;
import org.matswuuu.inventory.InventoryManager;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SlotManager {
    @Getter
    private static SlotManager slotManager;

    Map<UUID, SlotElement> slots = new HashMap<>();
    InventoryManager inventoryManager;
    EmptySlot emptySlot;
    BeeSlot beeSlot;

    public SlotManager(InventoryManager inventoryManager) {
        this.inventoryManager = inventoryManager;
        slotManager = this;

        emptySlot = new EmptySlot(inventoryManager);
        beeSlot = new BeeSlot(inventoryManager);

        ModTransfer.registerChannel("bss:create_slot", this::createSlot);
        ModTransfer.registerChannel("bss:slot_control", this::changeWorld);
        ModTransfer.registerChannel("bss:open_slot", this::openSlot);
        ModTransfer.registerChannel("bss:open_empty_slot", this::emptySlot);

        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 1)) return;

            val player = Enginex.getPlayer();
            var pos2 = player.getLookVec();
            val pos1 = Vec3d.of(player.getX(), player.getY() + 1.75, player.getZ());
            pos2 = Vec3d.of((pos1).getX() + pos2.getX() * 4.0, pos1.getY() + pos2.getY() * 4.0, pos1.getZ() + pos2.getZ() * 4.0);

            val iterator = slots.entrySet().iterator();
            Map.Entry<UUID, SlotElement> entry;
            do {
                if (!iterator.hasNext()) return;
            } while (BoundingBoxUtils.calculateIntercept((entry = iterator.next()).getValue().getBox(), pos1, pos2) == null);

            new ModTransfer()
                    .writeUUID(entry.getKey())
                    .send("bss:slot_click");
        });
    }

    public SlotElement getSlot(UUID uuid) {
        return slots.get(uuid);
    }

    public void createSlot(ModTransfer data) {
        val uuid = data.readUUID();
        val slot = new SlotElement(
                data.readDouble(),
                data.readDouble(),
                data.readDouble()
        );

        WorldContext.add(slot);
        slots.put(uuid, slot);
    }

    public void changeWorld(ModTransfer data) {
        val hiveWorld = data.readBoolean();

        val values = slots.values();
        for (val s : values) {
            if (hiveWorld) WorldContext.add(s);
            else WorldContext.remove(s);
        }
    }

    public void openSlot(ModTransfer data) {
        val uuid = data.readUUID();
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

        if (Enginex.getScreen() == null)
            beeSlot.open(uuid, rl, text);
    }

    public void emptySlot(ModTransfer data) {
        if (Enginex.getScreen() == null)
            emptySlot.open(data.readUUID());
    }
}
