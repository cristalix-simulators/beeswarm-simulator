package dev.matswuuu.simulator.beeswarm.egg;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.item.ItemDisplay;
import lombok.Data;

@Data
public abstract class BeeEgg implements GameObject {

    private String name;
    private String displayName;
    private String description;
    private ItemDisplay itemDisplay;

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
        return description;
    }

    @Override
    public Display getDisplay() {
        return itemDisplay;
    }

}
