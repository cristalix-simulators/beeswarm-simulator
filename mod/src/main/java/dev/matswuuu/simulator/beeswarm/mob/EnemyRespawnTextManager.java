package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.visual.VisualManager;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the respawn countdowns of the player's killed mobs while the server shows them.
 */
public class EnemyRespawnTextManager implements VisualManager<EnemyRespawnTextData, EnemyRespawnText> {

    private final Map<UUID, EnemyRespawnText> texts = new HashMap<>();

    @Override
    public String getType() {
        return EnemyRespawnTextData.TYPE;
    }

    @Override
    public EnemyRespawnText getVisualObject(UUID id) {
        return texts.get(id);
    }

    @Override
    public void add(EnemyRespawnTextData data) {
        EnemyRespawnText text = new EnemyRespawnText(data);
        texts.put(data.getId(), text);
        WorldContext.add(text);
    }

    @Override
    public void remove(EnemyRespawnText text) {
        texts.remove(text.getObjectId());
        WorldContext.remove(text);
    }

    @Override
    public void update(EnemyRespawnText text, EnemyRespawnTextData data) {
        text.applyData(data);
    }

}
