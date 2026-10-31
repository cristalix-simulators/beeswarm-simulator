package dev.matswuuu.simulator.beeswarm.egg;

import lombok.Data;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(callSuper = true)
@Data
public class SpecificBeeEgg extends BeeEgg {

    public static final String TYPE = "specific-bee-egg";

    private String beeName;

}
