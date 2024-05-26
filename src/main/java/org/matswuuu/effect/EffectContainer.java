package org.matswuuu.effect;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {

    final Effect effect;

    long time = System.currentTimeMillis();
    int amount;

}
