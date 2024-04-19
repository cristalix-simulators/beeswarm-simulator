package org.matswuuu.particle.field.sprinkler;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.matswuuu.entity.AbstractEntity;
import ru.cristalix.enginex.util.V3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class Sprinkler {
    List<Set<V3>> layers = new ArrayList<Set<V3>>();
    int x;
    int y;
    int z;
}
