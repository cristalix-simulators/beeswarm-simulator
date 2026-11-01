package dev.matswuuu.simulator.beeswarm.bee;

import dev.matswuuu.simulator.game.GameObject;
import dev.matswuuu.simulator.number.BigNumber;
import dev.matswuuu.simulator.rare.HasRarity;
import dev.matswuuu.simulator.rare.Rarity;
import dev.matswuuu.simulator.stat.HasStats;
import dev.matswuuu.simulator.stat.Stat;
import dev.matswuuu.simulator.visual.display.Display;
import dev.matswuuu.simulator.visual.display.model.ModelDisplay;
import lombok.Data;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Data
public class Bee implements GameObject, HasRarity, HasStats {

    public static final String TYPE = "bee";

    private String name;
    private String displayName;
    private Rarity rarity;
    private BigNumber gatherAmount;
    private BigNumber conversionAmount;
    private BigNumber damage;
    private BigNumber xp;
    private int level;
    private Set<Stat> rawStats = new LinkedHashSet<>();
    private ModelDisplay modelDisplay;
    private String gatherAnimation;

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
    public Display getDisplay() {
        return modelDisplay;
    }

    @Override
    public Rarity getRarity() {
        return rarity;
    }

    @Override
    public Collection<Stat> getStats() {
        return rawStats;
    }

    @Override
    public Collection<Stat> getRawStats() {
        return rawStats;
    }

}
