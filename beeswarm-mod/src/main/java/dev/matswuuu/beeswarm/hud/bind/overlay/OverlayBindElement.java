package dev.matswuuu.beeswarm.hud.bind.overlay;

import dev.matswuuu.beeswarm.hud.bind.BindElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class OverlayBindElement extends BindElement {

    int index;

}
