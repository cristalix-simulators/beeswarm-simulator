package org.matswuuu.item.craftable.usable.fieldboost.dice;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.item.craftable.usable.fieldboost.FieldBoostItem;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItem extends FieldBoostItem implements UsableItem  {

    int fieldAmount;

    public DiceItem(String name, String localizedName, String description,
                    Map<String, Integer> cost, double duration, double percent,
                    int fieldAmount) {
        super(name, localizedName, description, cost, "dice_boost", duration, 1, percent);
        this.fieldAmount = fieldAmount;
    }

}
