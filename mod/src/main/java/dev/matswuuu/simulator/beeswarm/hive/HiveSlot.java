package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.element.WorldCompoundDisplay;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.VisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.element.AbstractElement;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.model.type.WorldBedrockModel;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import lombok.Getter;

import java.util.UUID;

public class HiveSlot extends AbstractElement<HiveSlot> implements VisualObject {

    private final Text levelText;
    private WorldBedrockModel slotModel;

    @Getter
    private HiveSlotData data;

    public HiveSlot(HiveSlotData data) {
        this.data = data;
        this.levelText = new Text()
                .setScale(0.16)
                .setPos(new V3(-4, -4, 8))
                .setOrigin(new V3(0.5, 0.5, 0.5))
                .setRotation(new V3(0, 180, 0));
        setOrigin(new V3(0.5, 0, 0.5));
        addChild(levelText);
    }

    @Override
    public UUID getObjectId() {
        return data.getId();
    }

    public void applyData(HiveSlotData data) {
        this.data = data;
        setPos(MessageUtils.from(data.getPos()));
        setRotation(MessageUtils.from(data.getRotation()));
        setSize(new V3(1, 1, 1));

        updateSlotModel();
        updateLevelText();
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

    private void updateLevelText() {
        Bee occupant = data.getOccupant();
        levelText.setEnabled(occupant != null);
        levelText.setValue(occupant == null ? "" : String.valueOf(occupant.getLevel()));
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
