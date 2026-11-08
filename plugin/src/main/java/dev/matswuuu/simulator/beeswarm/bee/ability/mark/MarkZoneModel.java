package dev.matswuuu.simulator.beeswarm.bee.ability.mark;

import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.RotatableWorldObject;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.bukkit.Location;

/**
 * The visual of a mark: its outline on the ground and its model, drawn by the client.
 */
public class MarkZoneModel extends WorldVisualObject implements RotatableWorldObject {

    private final MarkZoneData data;

    /**
     * @param location the middle of the bottom of the mark; its yaw turns the model
     */
    public MarkZoneModel(Location location, double size, double height, ModelDisplay modelDisplay) {
        this.data = new MarkZoneData();
        super(location);
        data.setId(getId());
        data.setSize(size);
        data.setHeight(height);
        data.setModelDisplay(modelDisplay);
        setLocationAndRotation(location);
    }

    @Override
    public VisualObjectData serialize(VisualViewer visualViewer) {
        return data;
    }

    @Override
    public void setLocation(Location location) {
        super.setLocation(location);
        data.setPos(MessageUtils.toArray(location));
    }

    @Override
    public void setRotation(double[] rotation) {
        data.setRotation(rotation);
    }

}
