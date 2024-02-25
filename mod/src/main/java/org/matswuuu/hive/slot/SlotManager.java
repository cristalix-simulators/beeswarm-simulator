package org.matswuuu.hive.slot;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.math.Vec3d;
import lombok.Getter;
import lombok.val;
import lombok.var;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;

import java.util.*;

public class SlotManager {
    @Getter
    private static final Map<UUID, SlotElement> slots = new HashMap<>();

    public static void initialize() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 1)) return;

            val player = Enginex.getPlayer();
            var pos2 = player.getLookVec();
            val pos1 = Vec3d.of(player.getX(), player.getY() + 1.75, player.getZ());
            pos2 = Vec3d.of((pos1).getX() + pos2.getX() * 4.0, pos1.getY() + pos2.getY() * 4.0, pos1.getZ() + pos2.getZ() * 4.0);

            val iterator = slots.values().iterator();
            SlotElement slot;
            do {
                if (!iterator.hasNext()) return;
            } while (BoundingBoxUtils.calculateIntercept((slot = iterator.next()).getBox(), pos1, pos2) == null);

            slot.onClick();
        });
    }

    public static void createSlot(ModTransfer data) {
        val uuid = data.readUUID();
        val slot = new SlotElement(
                uuid,
                data.readDouble(),
                data.readDouble(),
                data.readDouble()
        );

        slots.put(uuid, slot);
    }

    public static void control(ModTransfer data) {
        if (data.readBoolean()) slots.values().forEach(WorldContext::add);
        else slots.values().forEach(WorldContext::remove);
    }

    public static void openSlot(ModTransfer data) {
        if (Enginex.getScreen() == null) new BeeSlot(data).open();
    }

    public static void emptySlot(ModTransfer data) {
        if (Enginex.getScreen() == null) new EmptySlot(data).open();
    }
}
