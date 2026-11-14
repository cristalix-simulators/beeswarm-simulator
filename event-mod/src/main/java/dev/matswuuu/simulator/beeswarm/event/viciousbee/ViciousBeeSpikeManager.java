package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.visual.VisualManager;
import dev.xdark.clientapi.event.lifecycle.GameLoop;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Draws the spikes of the vicious bee while the server shows them, moving the thrown ones along their
 * arcs every frame until they land.
 */
public class ViciousBeeSpikeManager implements VisualManager<ViciousBeeSpikeData, ViciousBeeSpike> {

    private final Map<UUID, ViciousBeeSpike> spikes = new HashMap<>();
    private final Set<ViciousBeeSpike> flying = new HashSet<>();

    @Override
    public void init() {
        Enginex.registerEvent(GameLoop.class, event -> flying.removeIf(spike -> !spike.updatePosition()));
    }

    @Override
    public String getType() {
        return ViciousBeeSpikeData.TYPE;
    }

    @Override
    public ViciousBeeSpike getVisualObject(UUID id) {
        return spikes.get(id);
    }

    @Override
    public void add(ViciousBeeSpikeData data) {
        ViciousBeeSpike spike = new ViciousBeeSpike(data);
        spikes.put(data.getId(), spike);
        track(spike);
        WorldContext.add(spike);
    }

    @Override
    public void remove(ViciousBeeSpike spike) {
        spikes.remove(spike.getObjectId());
        flying.remove(spike);
        WorldContext.remove(spike);
    }

    @Override
    public void update(ViciousBeeSpike spike, ViciousBeeSpikeData data) {
        spike.applyData(data);
        track(spike);
    }

    private void track(ViciousBeeSpike spike) {
        if (spike.updatePosition()) {
            flying.add(spike);
        } else {
            flying.remove(spike);
        }
    }

}
