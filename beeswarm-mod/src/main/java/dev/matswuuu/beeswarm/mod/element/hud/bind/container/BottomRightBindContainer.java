package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import ru.cristalix.enginex.element.VerticalLayout;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

import java.util.Collection;
import java.util.stream.Collectors;

public class BottomRightBindContainer extends VerticalLayout implements OverlayBindContainer {

    public static final String ID = "bottom-right-binds";

    public BottomRightBindContainer() {
        setId(ID);
        setSpacing(8);
        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);
    }

    @Override
    public Collection<OverlayBindElement> getBinds() {
        return getChildren().stream()
                .map(e -> (OverlayBindElement) e)
                .collect(Collectors.toList());
    }

    @Override
    public void addBinds(OverlayBindElement... binds) {
        addChild(binds);
    }

    @Override
    public void clearBinds() {
        clearChildren();
    }

}
