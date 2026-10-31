package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.util.CooldownUtils;
import dev.matswuuu.simulator.visual.VisualManager;
import dev.xdark.clientapi.event.input.MousePress;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class HiveSlotManager implements VisualManager<HiveSlotData, HiveSlot> {

    @Getter
    private final Map<UUID, HiveSlot> slots = new HashMap<>();
    @Getter
    private final HiveSlotMenu menu = new HiveSlotMenu();

    private HiveSlot getHoveredSlot() {
        return (HiveSlot) BoundingBoxUtil.getClosestVisibleElement(slots.values());
    }

    @Override
    public void init() {
        Enginex.registerEvent(MousePress.class, event -> {
            if (Enginex.getScreen() != null) return;
            if (event.getState()) return;
            if (event.getButton() != 1) return;

            HiveSlot hoveredSlot = getHoveredSlot();
            if (hoveredSlot == null || !hoveredSlot.getData().isAvailable()) return;

            CooldownUtils.execute("hive-slot-click", () -> {
                ClickHiveSlotPayload payload = new ClickHiveSlotPayload(hoveredSlot.getData().getSlotId());
                MessageService.get().sendJson(ClickHiveSlotPayload.CHANNEL, payload);
            }, 500, TimeUnit.MILLISECONDS);
        });

        MessageService.registerListener(
                OpenHiveSlotMenuPayload.class, OpenHiveSlotMenuPayload.CHANNEL,
                payload -> {
                    menu.setSlot(payload);
                    menu.open();
                }
        );
    }

    @Override
    public String getType() {
        return HiveSlotData.TYPE;
    }

    @Override
    public HiveSlot getVisualObject(UUID id) {
        return slots.get(id);
    }

    @Override
    public void add(HiveSlotData data) {
        HiveSlot slot = new HiveSlot(data);
        slots.put(data.getId(), slot);
        update(slot, data);
        WorldContext.add(slot);
    }

    @Override
    public void remove(HiveSlot slot) {
        slots.remove(slot.getObjectId());
        WorldContext.remove(slot);
    }

    @Override
    public void update(HiveSlot slot, HiveSlotData data) {
        slot.applyData(data);
    }

}
