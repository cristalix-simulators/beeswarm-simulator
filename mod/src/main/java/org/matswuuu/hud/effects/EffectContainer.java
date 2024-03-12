package org.matswuuu.hud.effects;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ProgressBar;

@Getter
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class EffectContainer {
    String name;
    int amount;
    double duration;
}