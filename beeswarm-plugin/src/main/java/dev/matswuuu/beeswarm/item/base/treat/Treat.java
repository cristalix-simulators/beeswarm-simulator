package dev.matswuuu.beeswarm.item.base.treat;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.InventoryItem;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;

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
