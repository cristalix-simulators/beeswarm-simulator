package org.matswuuu.hive.slot;

import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.math.Vec3d;
import lombok.Getter;
import lombok.val;
import org.matswuuu.BoundingBoxUtils;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Button;
import ru.cristalix.enginex.element.GuiScreen;
import ru.cristalix.enginex.renderer.contexts.WorldContext;
import ru.cristalix.enginex.util.ModTransfer;
import ru.cristalix.enginex.util.V3;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class SlotManager {
    @Getter
    private static final Map<UUID, SlotElement> slots = new HashMap<>();

    public static void initialize() {
        Enginex.registerEvent(MousePress.class, (event) -> {
            if (!event.getState() || (event.getButton() != 1)) return;

            EntityPlayerSP player = Enginex.getPlayer();
            Vec3d pos2 = player.getLookVec();
            Vec3d pos1 = Vec3d.of(player.getX(), player.getY() + 1.75, player.getZ());
            pos2 = Vec3d.of((pos1).getX() + pos2.getX() * 4.0, pos1.getY() + pos2.getY() * 4.0, pos1.getZ() + pos2.getZ() * 4.0);

            Iterator<SlotElement> iterator = slots.values().iterator();
            SlotElement slot;
            do {
                if (!iterator.hasNext()) return;
            } while (BoundingBoxUtils.calculateIntercept((slot = iterator.next()).getBox(), pos1, pos2) == null);

            slot.onClick();
        });
    }

    public static void createSlot(ModTransfer data) {
        UUID uuid = data.readUUID();
        SlotElement slot = new SlotElement(
                uuid,
                data.readDouble(),
                data.readDouble(),
                data.readDouble()
        );

        slots.put(uuid, slot);
    }

    public static void showAll(ModTransfer data) {
        slots.values().forEach(WorldContext::add);
    }

    public static void hideAll(ModTransfer data) {
        slots.values().forEach(WorldContext::remove);
    }

    public static void openSlot(ModTransfer data) {
        if (Enginex.getScreen() == null) new BeeSlot(data).open();
    }

    public static void emptySlot(ModTransfer data) {
        if (Enginex.getScreen() == null) new EmptySlot(data).open();
    }
}
