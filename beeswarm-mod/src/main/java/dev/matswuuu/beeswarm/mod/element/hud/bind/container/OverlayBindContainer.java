package dev.matswuuu.beeswarm.mod.element.hud.bind.container;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;

import java.util.Collection;

public interface OverlayBindContainer {

    Collection<OverlayBindElement> getBinds();

    void addBinds(OverlayBindElement... binds);

    void clearBinds();

}
