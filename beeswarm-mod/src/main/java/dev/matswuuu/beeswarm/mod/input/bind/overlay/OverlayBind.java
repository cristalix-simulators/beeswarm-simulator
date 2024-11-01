package dev.matswuuu.beeswarm.mod.input.bind.overlay;

import dev.matswuuu.beeswarm.mod.element.hud.bind.OverlayBindElement;
import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.xdark.clientapi.settings.KeyBinding;

public interface OverlayBind extends Bind {

    OverlayBindElement getElement();

    @Override
    default String getDescription() {
        return getElement().getDescription();
    }

    @Override
    default KeyBinding getKeyBinding() {
        return getElement().getKeyBinding();
    }

    @Override
    default void onKeyBindingChange(int newKey) {
        getElement().setKey(newKey);
    }

}
