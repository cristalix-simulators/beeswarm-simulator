package org.matswuuu.hud.effects;

import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EffectContainer {
    final String name;
    String texture;
    int amount;
    double duration;

    Text text;
    ProgressBar progressBar;
    Image image;

    public EffectContainer(String name, String texture, int amount, double duration) {
        this.name = name;
        this.texture = texture;
        this.amount = amount;
        this.duration = duration;
    }
}