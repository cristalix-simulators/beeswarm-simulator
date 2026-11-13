package dev.matswuuu.simulator.beeswarm.mob;

import dev.matswuuu.simulator.visual.VisualManager;
import gg.cristalix.enginex.render.context.type.WorldContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the respawn countdowns of the player's killed mobs while the server shows them.
 */
public class MobRespawnTextManager implements VisualManager<MobRespawnTextData, MobRespawnText> {

    private final Map<UUID, MobRespawnText> texts = new HashMap<>();

    @Override
    public String getType() {
        return MobRespawnTextData.TYPE;
    }

    @Override
    public MobRespawnText getVisualObject(UUID id) {
        return texts.get(id);
    }

    @Override
    public void add(MobRespawnTextData data) {
        MobRespawnText text = new MobRespawnText(data);
        texts.put(data.getId(), text);
        WorldContext.add(text);
    }

    @Override
    public void remove(MobRespawnText text) {
        texts.remove(text.getObjectId());
        WorldContext.remove(text);
    }

    @Override
    public void update(MobRespawnText text, MobRespawnTextData data) {
        text.applyData(data);
    }

}
