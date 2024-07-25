package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter;

import dev.matswuuu.beeswarm.item.craftable.usable.UsableItem;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldBoostItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.i18n.I18n;

import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Glitter extends FieldBoostItem implements UsableItem {

    public Glitter(String name, String localizedName, String description,
                    Map<String, Integer> cost, double duration, double percent) {
        super(name,
                localizedName,
                I18n.of(description, (int) (percent * 100) + "%"),
                cost,
                "glitter-boost",
                duration,
                1,
                percent
        );
    }

}
