package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.element.WorldCompoundDisplay;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

import java.util.UUID;

public class HiveSlot extends AbstractElement<HiveSlot> implements VisualObject {

    private static final double SLOT_WIDTH = 1.55;

    private WorldBedrockModel slotModel;
    private WorldCompoundDisplay occupantDisplay;

    @Getter
    private HiveSlotData data;

    public HiveSlot(HiveSlotData data) {
        this.data = data;
        setOrigin(new V3(0.5, 0, 0.5));
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(HiveSlotData data) {
        this.data = data;
        setPos(MessageUtils.from(data.getPos()));
        setRotation(MessageUtils.from(data.getRotation()));

        updateSlotModel();
        updateOccupant();
    }

    private void updateSlotModel() {
        if (slotModel != null) {
            removeChild(slotModel);
            slotModel = null;
        }

        ModelDisplay modelDisplay = data.getSlotModelDisplay();
        if (modelDisplay == null) return;

        this.slotModel = WorldCompoundDisplay.createModel(modelDisplay);
        addChild(slotModel);
    }

    private void updateOccupant() {
        if (occupantDisplay != null) {
            removeChild(occupantDisplay);
            occupantDisplay = null;
        }

        Bee occupant = data.getOccupant();
        Display display = occupant == null ? null : occupant.getDisplay();
        if (display == null) {
            setSize(new V3(SLOT_WIDTH, 1, SLOT_WIDTH));
            return;
        }

        this.occupantDisplay = new WorldCompoundDisplay()
                .apply(display)
                .setPos(new V3(0, -2, 0));
        addChild(occupantDisplay);

        double height = 1;
        if (display instanceof ModelDisplay) {
            double[] modelSize = ((ModelDisplay) display).getSize();
            if (modelSize != null && modelSize.length > 1) {
                height = modelSize[1];
            }
        }
        setSize(new V3(SLOT_WIDTH, height, SLOT_WIDTH));
    }

    @Override
    public HiveSlot setSize(V3 size) {
        setRenderSize(new V3(size.getX(), size.getY(), size.getZ()).multiply(16));
        return super.setSize(size);
    }

    @Override
    public void render(double partialTicks, double mouseX, double mouseY) {

    }

}
