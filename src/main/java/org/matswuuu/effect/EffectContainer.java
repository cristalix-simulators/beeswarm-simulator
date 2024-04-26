package org.matswuuu.effect;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {

    final Effect effect;

    int amount = 0;
    long time = System.currentTimeMillis();

}
