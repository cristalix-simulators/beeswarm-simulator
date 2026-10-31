package dev.matswuuu.simulator.beeswarm.sproutbean;

import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class SproutBean implements GameObject, CountableItem {

    public static final String TYPE = "sprout-bean";

    private String name;
    private String displayName;
    private String description;
    private TextureDisplay textureDisplay;
    /** Rewards rolled when the sprout bean is harvested. */
    private Set<SproutReward> rewards = new HashSet<>();
    private BigNumber quantity;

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
        return textureDisplay;
    }

    @Override
    public BigNumber getQuantity() {
        return quantity;
    }

    @Override
    public void setQuantity(BigNumber quantity) {
        this.quantity = quantity;
    }

}
