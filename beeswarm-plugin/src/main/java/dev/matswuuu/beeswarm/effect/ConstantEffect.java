package dev.matswuuu.beeswarm.effect;

import java.util.Map;

public class ConstantEffect implements Effect {

    @Override
    public String getEffectId() {
        return "";
    }

    @Override
    public String getTexture() {
        return "";
    }

    @Override
    public String getLocalizedName() {
        return "";
    }

    @Override
    public Map<String, Float> getBuffs() {
        return Map.of();
    }

    @Override
    public double getDuration() {
        return 0;
    }

}
