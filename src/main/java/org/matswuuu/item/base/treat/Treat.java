package org.matswuuu.item.base.treat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import org.matswuuu.item.InventoryItem;
import org.matswuuu.item.AbstractItem;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Treat extends AbstractItem implements InventoryItem {

    int bond;

    @JsonCreator
    public Treat(@JsonProperty String name,
                 @JsonProperty String localizedName,
                 @JsonProperty String description,
                 @JsonProperty int bond) {
        super(name, localizedName, description);
        this.bond = bond;
    }

}
