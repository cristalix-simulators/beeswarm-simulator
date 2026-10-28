package dev.matswuuu.simulator.beeswarm.royaljelly;

import dev.matswuuu.simulator.game.CountableItem;
import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.texture.TextureDisplay;
import lombok.Data;

import java.util.EnumMap;
import java.util.Map;

@Data
public class RoyalJelly implements GameObject, CountableItem {

    public static final String TYPE = "royal-jelly";

    private String name;
    private String displayName;
    private String description;
    private TextureDisplay textureDisplay;
    /**
     * Probability of rolling a bee of each rarity, within [0, 1].
     */
    private Map<Rarity, Double> probabilities = new EnumMap<>(Rarity.class);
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
