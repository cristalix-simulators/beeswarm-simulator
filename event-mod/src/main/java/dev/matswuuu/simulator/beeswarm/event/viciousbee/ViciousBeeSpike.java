package dev.matswuuu.simulator.beeswarm.event.viciousbee;

import dev.matswuuu.simulator.element.WorldCompoundDisplay;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.util.TimeUtil;
import lombok.Getter;

import java.util.UUID;

/**
 * One spike of the vicious bee: its model standing on the ground, or flying there along an arc if it
 * was thrown, see {@link ViciousBeeSpikeData}.
 */
public class ViciousBeeSpike extends AbstractElement<ViciousBeeSpike> implements VisualObject {

    private static final double PIXELS_PER_BLOCK = 16;
    private static final V3 BOTTOM_CENTER = new V3(0.5, 0, 0.5);
    /**
     * The box the spike is culled by, in blocks.
     */
    private static final V3 SIZE = new V3(1, 2, 1);

    @Getter
    private ViciousBeeSpikeData data;
    private WorldBedrockModel model;
    private V3 to;
    /**
     * Where a thrown spike flies from, {@code null} once it has landed or if it was not thrown.
     */
    private V3 from;
    /**
     * The height the arc of a thrown spike bends towards, see {@link #updatePosition()}.
     */
    private double controlY;
    /**
     * {@link TimeUtil#monotonicMillis()} a thrown spike set off at.
     */
    private long flightStart;

    public ViciousBeeSpike(ViciousBeeSpikeData data) {
        setOrigin(BOTTOM_CENTER);
        V3 pixelSize = SIZE.multiply(PIXELS_PER_BLOCK);
        setSize(pixelSize);
        setRenderSize(pixelSize);
        applyData(data);
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(ViciousBeeSpikeData data) {
        this.data = data;
        this.to = MessageUtils.from(data.getPos());

        double[] from = data.getFrom();
        if (from != null && from.length == 3 && data.getFlightMillis() > 0) {
            this.from = MessageUtils.from(from);
            this.flightStart = TimeUtil.monotonicMillis();
            // A quadratic arc peaks halfway between its ends and its control point.
            double peak = Math.max(this.from.getY(), to.getY()) + data.getArcHeight();
            this.controlY = 2 * peak - (this.from.getY() + to.getY()) / 2;
        } else {
            this.from = null;
        }

        updateModel();
        updatePosition();
    }

    private void updateModel() {
        if (model != null) {
            removeChild(model);
            model = null;
        }

        ModelDisplay modelDisplay = data.getModelDisplay();
        if (modelDisplay == null || !modelDisplay.isValid()) return;

        model = WorldCompoundDisplay.createModel(modelDisplay);
        model.setOrigin(BOTTOM_CENTER);
        model.setAlign(BOTTOM_CENTER);
        model.setRotation(new V3(0, data.getYaw(), 0));
        addChild(model);
    }

    /**
     * Places the spike where it is now: on its arc while it flies, where it stands otherwise.
     *
     * @return whether the spike is still flying
     */
    public boolean updatePosition() {
        if (from == null) {
            setPos(to);
            return false;
        }

        double progress = (TimeUtil.monotonicMillis() - flightStart) / (double) data.getFlightMillis();
        if (progress >= 1) {
            from = null;
            setPos(to);
            return false;
        }

        double t = Math.max(0, progress);
        double u = 1 - t;
        setPos(new V3(
                from.getX() + (to.getX() - from.getX()) * t,
                u * u * from.getY() + 2 * u * t * controlY + t * t * to.getY(),
                from.getZ() + (to.getZ() - from.getZ()) * t
        ));
        return true;
    }

    /**
     * Draws nothing itself: the model is a child, drawn on its own.
     */
    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {
    }

}
