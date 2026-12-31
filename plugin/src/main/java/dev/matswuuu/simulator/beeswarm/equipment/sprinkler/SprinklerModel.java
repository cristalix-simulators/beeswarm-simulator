package dev.matswuuu.simulator.beeswarm.equipment.sprinkler;

import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.RotatableWorldObject;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.bukkit.Location;

import java.time.Duration;

/**
 * The visual of a placed sprinkler: the outline of its area on the ground and its model, drawn by
 * the client, which also splashes particles over the area every use.
 */
public class SprinklerModel extends WorldVisualObject implements RotatableWorldObject {

    private final SprinklerData data;

    /**
     * @param location the middle of the bottom of the sprinkler; its yaw turns the model
     * @param radius   the radius of the drawn area, in blocks
     */
    public SprinklerModel(Location location, double radius, ModelDisplay modelDisplay, Duration usageInterval) {
        this.data = new SprinklerData();
        super(location);
        data.setId(getId());
        data.setRadius(radius);
        data.setModelDisplay(modelDisplay);
        data.setUsageInterval(usageInterval);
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
