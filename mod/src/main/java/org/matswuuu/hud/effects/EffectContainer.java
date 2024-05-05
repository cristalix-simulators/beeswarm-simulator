package org.matswuuu.hud.effects;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
public class EffectContainer {

    final String name;
    final Text text;
    final ProgressBar progressBar;
    final AbstractElement bgRectangle;

    String texture;
    int amount;
    double duration;

}