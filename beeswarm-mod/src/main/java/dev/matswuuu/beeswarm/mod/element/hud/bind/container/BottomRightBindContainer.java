package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.event.component.SocialsUpdateStateEvent;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;

import java.util.Collection;
import java.util.stream.Collectors;

@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class BottomRightBindContainer extends VerticalLayout implements OverlayBindContainer {

    public static final String ID = "bottom-right-binds";

    boolean collapsed;

    public BottomRightBindContainer() {
        setId(ID);
        setSpacing(8);
        setPos(new V3(-4, -36));
        setOriginAndAlign(Relative.BOTTOM_RIGHT);

        registerEvent(SocialsUpdateStateEvent.class, event -> {
            if (collapsed) return;
            val menuOpened = event.isMenuOpened();
            setPos(menuOpened ? new V3(-80, -36) : new V3(-4, -36));
        });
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
