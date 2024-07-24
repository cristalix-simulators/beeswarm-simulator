package dev.matswuuu.beeswarm.hud.bind.overlay.hotbar;

import dev.matswuuu.beeswarm.hud.bind.BindManager;
import dev.matswuuu.beeswarm.hud.bind.overlay.OverlayBindManager;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.renderer.contexts.Overlay;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.math.V3;

public class HotBarManager extends OverlayBindManager {

    public HotBarManager(BindManager bindManager) {
        super(new HorizontalLayout(10), bindManager);
        layout.setPos(new V3(0, -10)).setOriginAndAlign(Relative.BOTTOM);
    }

    @Override
    public void initialize() {
        Overlay.add(layout);
        //    not done yet    createBind("2", QuestScreen.key, "quests",
        //    not done yet            (e) -> questManager.open());
    }

}
