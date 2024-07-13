package org.matswuuu.item;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
@Data
public abstract class AbstractItem {

    String name;
    String localizedName;
    String description;

}
