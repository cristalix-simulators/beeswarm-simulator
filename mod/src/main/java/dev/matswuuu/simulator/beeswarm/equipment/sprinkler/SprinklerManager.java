package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.visual.VisualManager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the player's placed sprinklers while the server shows them and splashes their particles.
 */
public class SprinklerManager implements VisualManager<SprinklerData, SprinklerVisual> {

    private final Map<UUID, SprinklerVisual> sprinklers = new HashMap<>();

    @Override
    public void init() {
        Enginex.registerEvent(GameTickPre.class, event -> tick());
    }

    private void tick() {
        if (sprinklers.isEmpty() || Enginex.getPlayer() == null) return;

        long now = System.currentTimeMillis();
        for (SprinklerVisual sprinkler : sprinklers.values()) {
            sprinkler.tick(now);
        }
    }

    @Override
    public String getType() {
        return SprinklerData.TYPE;
    }

    @Override
    public SprinklerVisual getVisualObject(UUID id) {
        return sprinklers.get(id);
    }

    @Override
    public void add(SprinklerData data) {
        SprinklerVisual sprinkler = new SprinklerVisual(data);
        sprinklers.put(data.getId(), sprinkler);
        WorldContext.add(sprinkler);
    }

    @Override
    public void remove(SprinklerVisual sprinkler) {
        sprinklers.remove(sprinkler.getObjectId());
        WorldContext.remove(sprinkler);
    }

    @Override
    public void update(SprinklerVisual sprinkler, SprinklerData data) {
        sprinkler.applyData(data);
    }

}
