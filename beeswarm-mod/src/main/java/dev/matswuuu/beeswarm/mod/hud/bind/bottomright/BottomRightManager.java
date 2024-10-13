package dev.matswuuu.beeswarm.mod.hud.bind.bottomright;

import dev.matswuuu.beeswarm.mod.hud.bind.OverlayBindManager;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class BottomRightManager extends OverlayBindManager {

    public BottomRightManager(BindManager bindManager) {
        super(new VerticalLayout(8), bindManager);
        layout.setPos(new V3(-6, -40)).setOriginAndAlign(Relative.BOTTOM_RIGHT);
    }

}
