package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.visual.VisualManager;
import gg.cristalix.enginex.render.context.type.WorldContext;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HiveSlotManager implements VisualManager<HiveSlotData, HiveSlot> {

    @Getter
    private final Map<UUID, HiveSlot> slots = new HashMap<>();
    @Getter
    private final HiveSlotMenu menu = new HiveSlotMenu();

    @Override
    public void init() {
        MessageService.registerListener(
                OpenHiveSlotMenuPayload.class, OpenHiveSlotMenuPayload.CHANNEL,
                payload -> {
                    menu.setSlot(payload.getSlotId(), payload.getOccupantBee());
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
