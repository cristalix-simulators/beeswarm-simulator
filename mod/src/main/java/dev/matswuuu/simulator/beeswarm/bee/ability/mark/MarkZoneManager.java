package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.simulator.visual.VisualManager;
import dev.xdark.clientapi.entity.EntityPlayerSP;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.color.Color;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.math.boundingbox.AxisAlignedBB;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the player's marks while the server shows them. Every mark turns green while the player
 * stands in any of them and is white otherwise.
 */
public class MarkZoneManager implements VisualManager<MarkZoneData, MarkZone> {

    private final Map<UUID, MarkZone> zones = new HashMap<>();

    @Override
    public void init() {
        Enginex.registerEvent(GameLoop.class, event -> updateColors());
    }

    private void updateColors() {
        if (zones.isEmpty()) return;

        EntityPlayerSP player = Enginex.getPlayer();
        if (player == null) return;

        AxisAlignedBB playerBox = new AxisAlignedBB(player.getEntityBoundingBox());
        boolean inside = false;
        for (MarkZone zone : zones.values()) {
            if (zone.getArea().intersectsWith(playerBox)) {
                inside = true;
                break;
            }
        }

        Color color = inside ? Palette.GREEN : Palette.WHITE;
        for (MarkZone zone : zones.values()) {
            zone.setColor(color);
        }
    }

    @Override
    public String getType() {
        return MarkZoneData.TYPE;
    }

    @Override
    public MarkZone getVisualObject(UUID id) {
        return zones.get(id);
    }

    @Override
    public void add(MarkZoneData data) {
        MarkZone zone = new MarkZone(data);
        zones.put(data.getId(), zone);
        WorldContext.add(zone);
    }

    @Override
    public void remove(MarkZone zone) {
        zones.remove(zone.getObjectId());
        zone.markRemoved();
        WorldContext.remove(zone);
    }

    @Override
    public void update(MarkZone zone, MarkZoneData data) {
        zone.applyData(data);
    }

}
