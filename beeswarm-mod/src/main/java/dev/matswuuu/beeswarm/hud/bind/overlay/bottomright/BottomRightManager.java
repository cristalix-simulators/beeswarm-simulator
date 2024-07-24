package dev.matswuuu.beeswarm.hud.bind.overlay.bottomright;

import dev.matswuuu.beeswarm.hud.bind.BindManager;
import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindManager;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class BottomRightManager extends OverlayBindManager {

    public BottomRightManager(BindManager bindManager) {
        super(new VerticalLayout(5), bindManager);
        layout.setPos(new V3(-10, -30)).setOriginAndAlign(Relative.BOTTOM_RIGHT);
    }

}
