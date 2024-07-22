package dev.matswuuu.beeswarm.item;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Data
public abstract class AbstractItem {

    String name;
    String localizedName;
    String description;

}
