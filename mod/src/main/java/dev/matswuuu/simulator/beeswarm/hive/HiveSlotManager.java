package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.message.MessageService;
import dev.matswuuu.simulator.SimulatorMod;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.element.HudService;
import dev.matswuuu.simulator.player.hud.TopHud;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.util.CooldownUtils;
import dev.matswuuu.simulator.visual.VisualManager;
import dev.xdark.clientapi.event.input.MousePress;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.render.font.Font;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.boundingbox.util.BoundingBoxUtil;
import gg.cristalix.enginex.render.context.type.Overlay;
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
    private final HoverInfo hoverInfo = new HoverInfo();

    private HiveSlot getHoveredSlot() {
        return (HiveSlot) BoundingBoxUtil.getClosestVisibleElement(slots.values());
    }

    @Override
    public void init() {
        Enginex.registerEvent(GameTickPre.class, event -> {
            TopHud topHud = SimulatorMod.get().getBean(HudService.class).getTopHud();

            HiveSlot hoveredSlot = getHoveredSlot();
            if (hoveredSlot == null) {
                hoverInfo.setEnabled(false);
                topHud.setEnabled(true);
                return;
            }

            HiveSlotData hoveredData = hoveredSlot.getData();
            Text slotText = new Text(hoveredData.getDisplayName())
                    .setFont(Font.MINECRAFT_FIVE)
                    .setOriginAndAlign(Relative.CENTER);
            Text footerText = new Text(hoveredData.isAvailable() ? "\uE3FF §7Открыть" : "\uE34F §cСлот недоступен")
                    .setOriginAndAlign(Relative.CENTER);

            Bee occupant = hoveredData.getOccupant();
            if (occupant == null) {
                hoverInfo.setElements(slotText, footerText);
            } else {
                Rarity rarity = occupant.getRarity();
                String textColor = rarity == null ? "" : rarity.getTextColor();

                Text occupantText = new Text(textColor + occupant.getDisplayName())
                        .setFont(Font.MINECRAFT_FIVE)
                        .setScale(1.24)
                        .setOriginAndAlign(Relative.CENTER);
                hoverInfo.setElements(slotText, occupantText, footerText);
            }

            hoverInfo.setEnabled(true);
            topHud.setEnabled(false);
        });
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

        Overlay.add(hoverInfo);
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
