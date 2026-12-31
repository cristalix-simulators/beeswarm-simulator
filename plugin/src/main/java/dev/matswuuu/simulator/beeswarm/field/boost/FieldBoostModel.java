package dev.matswuuu.simulator.beeswarm.field.boost;

import dev.matswuuu.simulator.beeswarm.field.FieldBoostData;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import dev.matswuuu.world.zone.WorldZone;

/**
 * The visual of one boosted field: glitter over its zone, drawn by the client. It is anchored at
 * the center of the zone, so the core shows it while the viewer has that chunk loaded.
 */
public class FieldBoostModel extends WorldVisualObject {

    private final FieldBoostData data;

    public FieldBoostModel(WorldZone zone) {
        super(zone.getCenter());
        this.data = new FieldBoostData();
        data.setId(getId());
        data.setMin(MessageUtils.toArray(zone.getMin()));
        data.setMax(MessageUtils.toArray(zone.getMax()));
    }

    @Override
    public VisualObjectData serialize(VisualViewer visualViewer) {
        return data;
    }

}
