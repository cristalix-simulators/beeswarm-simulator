package org.matswuuu.item.special.sprout.data;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.ProbabilityMap;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class MagicBean extends AbstractItem implements UsableItem {

    ProbabilityMap<String> sprouts;

    public MagicBean(String name, String localizedName, String description, ProbabilityMap<String> sprouts) {
        super(name, localizedName, description);
        this.sprouts = sprouts;
    }

}
