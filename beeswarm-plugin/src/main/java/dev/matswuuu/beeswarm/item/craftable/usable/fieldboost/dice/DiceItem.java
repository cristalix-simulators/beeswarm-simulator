package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import dev.matswuuu.beeswarm.utils.Utils;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.List;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DiceItem extends FieldBoostItem implements UsableItem {

    int fieldAmount;

    public DiceItem(String name, Map<String, Integer> cost,
                    double duration, double percent, int fieldAmount) {
        super(name, cost, "dice-boost", duration, 1, percent);
        this.fieldAmount = fieldAmount;
    }

}
