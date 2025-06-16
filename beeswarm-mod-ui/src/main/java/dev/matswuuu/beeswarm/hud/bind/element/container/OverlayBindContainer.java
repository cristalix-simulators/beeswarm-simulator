package dev.matswuuu.beeswarm.hud.bind.element.container;

import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;

import java.util.Collection;

public interface OverlayBindContainer {

    Collection<OverlayBindElement> getBinds();

    void addBinds(OverlayBindElement... binds);

    void clearBinds();

}
