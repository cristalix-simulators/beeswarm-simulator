package dev.matswuuu.simulator.beeswarm.event.viciousbee.spike;

import dev.matswuuu.simulator.beeswarm.event.viciousbee.ViciousBeeSpikeData;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import org.bukkit.Location;

/**
 * The visual of a spike, drawn by the client, see {@link ViciousBeeSpikeData}.
 */
public class SpikeModel extends WorldVisualObject {

    private final ViciousBeeSpikeData data;

    /**
     * @param location where the spike stands, the middle of its bottom
     */
    public SpikeModel(Location location, double yaw, ModelDisplay modelDisplay) {
        this.data = new ViciousBeeSpikeData();
        super(location);
        data.setId(getId());
        data.setYaw(yaw);
        data.setModelDisplay(modelDisplay);
    }

    /**
     * Makes the spike a thrown one, which flies to where it stands first.
     */
    public void setFlight(Location from, long flightMillis, double arcHeight) {
        data.setFrom(MessageUtils.toArray(from));
        data.setFlightMillis(flightMillis);
        data.setArcHeight(arcHeight);
    }

    /**
     * Makes a thrown spike one that stands where it landed, so a client sent it again, as when its
     * visuals are refreshed, does not see it fly once more.
     */
    public void land() {
        data.setFrom(new double[0]);
        data.setFlightMillis(0);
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

}
