package org.matswuuu.item.base.treat;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.AbstractItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem implements InventoryItem {

    int bond;

    public Treat(String name, String localizedName, String description, int bond) {
        super(name, localizedName, description);
        this.bond = bond;
    }

}
