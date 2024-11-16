package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.element.hud.healthbar.HealthBar;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import ru.cristalix.enginex.Enginex;
import ru.cristalix.enginex.element.Container;
import ru.cristalix.enginex.element.HorizontalLayout;
import ru.cristalix.enginex.element.ProgressBar;
import ru.cristalix.enginex.event.tick.PreTickEvent;
import ru.cristalix.enginex.util.Relative;
import ru.cristalix.enginex.util.color.Palette;
import ru.cristalix.enginex.util.math.V3;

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
        addChild(layout, new HealthBar());
    }

    @Override
    public Collection<OverlayBindElement> getBinds() {
        return layout.getChilds().stream()
                .map(e -> (OverlayBindElement) e)
                .collect(Collectors.toList());
    }

    @Override
    public void addBinds(OverlayBindElement... binds) {
        layout.addChild(binds);
    }

    @Override
    public void clearBinds() {
        layout.clearChilds();
    }

}
