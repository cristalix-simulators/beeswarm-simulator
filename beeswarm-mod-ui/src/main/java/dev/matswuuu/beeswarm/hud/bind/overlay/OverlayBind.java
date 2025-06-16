package dev.matswuuu.beeswarm.hud.bind.overlay;

import dev.matswuuu.beeswarm.Bind;
import dev.matswuuu.beeswarm.hud.bind.element.OverlayBindElement;
import dev.xdark.clientapi.settings.KeyBinding;

public interface OverlayBind extends Bind {

    OverlayBindElement getElement();

    @Override
    default KeyBinding buildKeyBinding() {
        return getElement().getKeyBinding();
    }

    @Override
    default void onKeyBindingChange(int newKey) {
        getElement().setKey(newKey);
    }

}
