package dev.matswuuu.beeswarm.item.shopitem.tool;

import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;


import java.util.*;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Tool extends AbstractShopItem {

    int patches;
    int pollen;
    Pattern pattern;
    long cooldown;
    Field.FlowerColor color;

    public Tool(String name, String localizedName, String description, String shop,
                long price, Map<String, Integer> shopCost, Map<String, Double> stats,
                int patches, int pollen, String pattern, long cooldown, String color) {
        super(name, localizedName, description, shop, price, shopCost, stats, "TOOL");
        this.patches = patches;
        this.pollen = pollen;
        this.pattern = Pattern.PatternEnum.valueOf(pattern).getPattern();
        this.cooldown = cooldown;
        this.color = color == null ? Field.FlowerColor.ANY : Field.FlowerColor.valueOf(color);
    }

}
