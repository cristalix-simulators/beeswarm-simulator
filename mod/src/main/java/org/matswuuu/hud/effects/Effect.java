package org.matswuuu.hud.effects;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ru.cristalix.enginex.element.Image;
import ru.cristalix.enginex.element.ProgressBar;

@Getter
@AllArgsConstructor
public class Effect {
    private final Image image;
    private final ProgressBar progressBar;
    private final String ability;
}