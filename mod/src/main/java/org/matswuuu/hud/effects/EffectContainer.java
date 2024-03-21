package org.matswuuu.hud.effects;

import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.element.Text;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class EffectContainer {
    final String name;
    @NonNull
    String texture;
    @NonNull
    Integer amount;
    @NonNull
    Double duration;

    Text text;
    ProgressBar progressBar;
    Image image;
}