package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.healthbar.PlayerHealthBar;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.stream.Collectors;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class HotBarContainer extends Container implements OverlayBindContainer {

    HorizontalLayout layout;

    public HotBarContainer() {
        layout = new HorizontalLayout(8)
                .setOriginAndAlign(Relative.BOTTOM);

        setSize(new V3(292, 80));
        setPosY(-4);
        setOriginAndAlign(Relative.BOTTOM);
        addChild(layout, new PlayerHealthBar());
    }

    @Override
    public Collection<OverlayBindElement> getBinds() {
        return layout.getChildren().stream()
                .map(e -> (OverlayBindElement) e)
                .collect(Collectors.toList());
    }

    @Override
    public void addBinds(OverlayBindElement... binds) {
        layout.addChild(binds);
    }

    @Override
    public void clearBinds() {
        layout.clearChildren();
    }

}
