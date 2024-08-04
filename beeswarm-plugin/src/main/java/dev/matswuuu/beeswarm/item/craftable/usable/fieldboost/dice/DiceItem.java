package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DiceItem extends FieldBoostItem {

    int fieldAmount;

    public DiceItem(String name, Map<String, Integer> cost,
                    double duration, double percent, int fieldAmount) {
        super(name, cost, "dice-boost", duration, percent);
        this.fieldAmount = fieldAmount;
    }

}
