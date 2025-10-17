package dev.matswuuu.beeswarm.data.reward;

import dev.matswuuu.beeswarm.data.item.AbstractItem;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

@Data
@FieldDefaults(level = AccessLevel.PROTECTED)
public class AbstractReward {

    public static final Map<String, Class<?>> TYPE_MAP = new HashMap<>();

    static {
        TYPE_MAP.put("default", Reward.class);
        TYPE_MAP.put("p13n", P13nReward.class);
        TYPE_MAP.put("item-modifier", ItemModifierReward.class);
    }

    String clazz = "default";

    String name;
    double probability;

    public String getLocalizedName() {
        return name;
    }

    public String getTexture() {
        return name;
    }

    public String getClazz() {
        if (!clazz.equals("default")) return clazz;
        return TYPE_MAP.entrySet().stream()
                .filter(e -> e.getValue().equals(getClass()))
                .findFirst()
                .map(Map.Entry::getKey)
                .orElse("default");
    }

    public double getProbability() {
        return probability == 0 ? 1 : probability;
    }

    public boolean randomize() {
        return new Random().nextDouble(0, 1) <= getProbability();
    }

}
