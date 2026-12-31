package dev.matswuuu.simulator.beeswarm.egg;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEgg extends BeeEgg {

    public static final String TYPE = "specific-bee-egg";

    @SerializedName("beeName")
    private String beeName;
    @SerializedName("beeDisplayName")
    private String beeDisplayName;

    @Override
    public List<String> getExtraDescription() {
        List<String> description = super.getExtraDescription();
        description.add(String.format("Пчела %s«%s»", getRarity().getTextColor(), beeDisplayName));
        return description;
    }

}
