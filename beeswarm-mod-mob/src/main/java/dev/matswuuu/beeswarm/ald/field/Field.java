package dev.matswuuu.beeswarm.ald.field;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Field {

    String name;
    String world;
    Collection<V3> area;

    @NonFinal
    Sprout sprout;

}
