package org.matswuuu.item;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

@Setter
@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PROTECTED, makeFinal = true)
public abstract class AbstractItem {

    String name;
    String localizedName;
    String description;
    String wordDescription;

    @NonFinal
    int index;

}
