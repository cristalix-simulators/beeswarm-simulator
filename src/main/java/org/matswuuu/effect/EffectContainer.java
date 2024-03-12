package org.matswuuu.effect;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class EffectContainer {
    final Effect effect;

    int amount = 0;
    long time = System.currentTimeMillis();
}
