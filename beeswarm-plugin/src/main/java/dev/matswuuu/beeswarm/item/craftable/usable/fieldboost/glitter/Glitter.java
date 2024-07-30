package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter;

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
public class Glitter extends FieldBoostItem implements UsableItem {

    public Glitter(String name, Map<String, Integer> cost,
                   double duration, double percent) {
        super(name, cost, "glitter-boost", duration, 1, percent);
    }

}
