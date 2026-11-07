package dev.matswuuu.simulator.beeswarm.egg;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEgg extends BeeEgg {

    public static final String TYPE = "specific-bee-egg";

    @SerializedName("beeName")
    private String beeName;

}
