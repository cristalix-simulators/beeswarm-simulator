package dev.matswuuu.simulator.beeswarm.hive;

import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.beeswarm.player.BeeSwarmPlayer;
import dev.matswuuu.simulator.util.MessageUtils;
import dev.matswuuu.simulator.visual.RotatableWorldObject;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.VisualViewer;
import dev.matswuuu.simulator.visual.WorldVisualObject;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Setter;
import org.bukkit.Location;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

@Setter
public class HiveSlotModel extends WorldVisualObject implements RotatableWorldObject {

    private final HiveSlotData data;
    private Function<BeeSwarmPlayer, Bee> occupantProvider = _ -> null;
    private Predicate<BeeSwarmPlayer> availableProvider = _ -> true;
    private ModelDisplay modelDisplay;
    /**
     * key = bee name
     */
    private Map<String, String> beeTextures = Map.of();
    private String emptyTexture;

    public HiveSlotModel(Location location) {
        this.data = new HiveSlotData();
        super(location);
        data.setId(getId());
        setLocationAndRotation(location);
    }

    @Override
    public VisualObjectData serialize(VisualViewer visualViewer) {
        BeeSwarmPlayer player = (BeeSwarmPlayer) visualViewer;
        HiveSlotData data = this.data.copy();
        Bee occupant = occupantProvider.apply(player);
        data.setOccupant(occupant);
        data.setSlotModelDisplay(getModelDisplay(occupant));
        data.setAvailable(availableProvider.test(player));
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

    private ModelDisplay getModelDisplay(Bee occupant) {
        if (modelDisplay == null) return null;

        String texture = occupant == null ? null : beeTextures.get(occupant.getName());
        if (texture == null || texture.isBlank()) {
            texture = emptyTexture;
        }
        if (texture == null) return modelDisplay;

        ModelDisplay display = modelDisplay.copy();
        display.setSize(modelDisplay.getSize().clone());
        display.setTexturePath(texture);
        return display;
    }

    public void setSlotId(int slotId) {
        data.setSlotId(slotId);
    }

    public void setDisplayName(String displayName) {
        data.setDisplayName(displayName);
    }

}
