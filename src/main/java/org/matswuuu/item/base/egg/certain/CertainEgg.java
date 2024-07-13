package org.matswuuu.item.base.egg.certain;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.hive.bee.BeeType;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.InventoryItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CertainEgg extends AbstractItem implements InventoryItem {

    BeeType beeType;

    public CertainEgg(String name, String description, BeeType beeType) {
        super(name, "beeswarm.item.egg.certainegg.localizedname", description);
        this.beeType = beeType;
    }

}
