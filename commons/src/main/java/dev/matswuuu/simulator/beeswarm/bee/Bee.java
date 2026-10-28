package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.game.GameObject;
import lombok.Data;

@Data
public class Bee implements GameObject {

    public static final String TYPE = "bee";

    private String name;
    private String displayName;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDescription() {
        return "";
    }

}
