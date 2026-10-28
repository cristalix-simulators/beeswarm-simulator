package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.HasRarity;
import dev.matswuuu.simulator.rare.Rarity;
import lombok.Data;

import java.util.List;

@Data
public class Bee implements GameObject, HasRarity {

    public static final String TYPE = "bee";

    private String name;
    private String displayName;
    private Rarity rarity;
    private BigNumber conversionAmount;
    private BigNumber xp;

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String getDisplayNameColor() {
        return HasRarity.super.getDisplayNameColor();
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public List<String> getExtraDescription() {
        return HasRarity.super.getExtraDescription();
    }

    @Override
    public Rarity getRarity() {
        return rarity;
    }

}
