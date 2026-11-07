package dev.matswuuu.simulator.beeswarm.hive;

import com.google.gson.annotations.SerializedName;
import dev.matswuuu.simulator.beeswarm.bee.Bee;
import dev.matswuuu.simulator.visual.VisualObjectData;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.util.UUID;

@Data
public class HiveSlotData implements VisualObjectData {

    public static final String TYPE = "hive-slot";

    @SerializedName("id")
    private UUID id;
    @SerializedName("slotId")
    private int slotId;
    @SerializedName("slotModelDisplay")
    private ModelDisplay slotModelDisplay;
    @SerializedName("pos")
    private double[] pos;
    @SerializedName("rotation")
    private double[] rotation = {};
    @SerializedName("displayName")
    private String displayName;

    @SerializedName("occupant")
    private Bee occupant;
    @SerializedName("available")
    private boolean available;

    @Override
    public UUID getId() {
        return id;
    }

    @Override
    public String getType() {
        return TYPE;
    }

    @Override
    public String getKey() {
        return null;
    }

    public HiveSlotData copy() {
        HiveSlotData data = new HiveSlotData();
        data.setId(getId());
        data.setSlotId(getSlotId());
        data.setSlotModelDisplay(getSlotModelDisplay());
        data.setPos(getPos());
        data.setRotation(getRotation());
        data.setDisplayName(getDisplayName());
        return data;
    }

}
