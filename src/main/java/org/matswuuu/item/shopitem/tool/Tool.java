package org.matswuuu.item.shopitem.tool;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.field.Field;
import org.matswuuu.user.Equipment;
import org.matswuuu.item.shopitem.AbstractShopItem;
import org.matswuuu.user.Stats;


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
        this.color = Field.FlowerColor.valueOf(color);
    }

}
