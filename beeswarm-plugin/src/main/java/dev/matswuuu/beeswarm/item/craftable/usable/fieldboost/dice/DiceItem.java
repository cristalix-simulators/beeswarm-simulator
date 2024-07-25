package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.dice;

import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DiceItem extends FieldBoostItem implements UsableItem {

    int fieldAmount;

    public DiceItem(String name, String localizedName, String description,
                    Map<String, Integer> cost, double duration, double percent,
                    int fieldAmount) {
        super(name,
                localizedName,
                I18n.of(description, (int) (percent * 100) + "%"),
                cost,
                "dice-boost",
                duration,
                1,
                percent
        );
        this.fieldAmount = fieldAmount;
    }

}
