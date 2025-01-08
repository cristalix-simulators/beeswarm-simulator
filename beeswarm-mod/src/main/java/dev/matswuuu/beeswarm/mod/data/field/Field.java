package dev.matswuuu.beeswarm.mod.data.field;

import dev.matswuuu.beeswarm.mod.element.hud.field.sprout.Sprout;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.util.math.V3;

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
