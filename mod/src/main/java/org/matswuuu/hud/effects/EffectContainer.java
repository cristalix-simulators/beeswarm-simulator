package org.matswuuu.hud.effects;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.*;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class EffectContainer {

    final String name;
    String texture;
    int amount;
    double duration;

    Text text;
    ProgressBar progressBar;
    AbstractElement bgRectangle;

    public EffectContainer(String name, String texture, int amount, double duration) {
        this.name = name;
        this.texture = texture;
        this.amount = amount;
        this.duration = duration;
    }

}