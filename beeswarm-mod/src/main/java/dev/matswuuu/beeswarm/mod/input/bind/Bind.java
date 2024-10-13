package dev.matswuuu.beeswarm.mod.input.bind;

import dev.xdark.clientapi.settings.KeyBinding;

public interface Bind {

    String getDescription();

    KeyBinding getKeyBinding();

    void onPress();

    default int getKey() {
        return getKeyBinding().getKeyCode();
    }

    default void onKeyBindingChange(int newKey) {

    }

}
