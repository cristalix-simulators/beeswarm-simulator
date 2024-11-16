package dev.matswuuu.beeswarm.mod.input.bind;

import dev.xdark.clientapi.settings.KeyBinding;

public interface Bind {

    String CATEGORY = "Настройки BeeSwarm";

    KeyBinding getKeyBinding();

    void onPress();

    default String getDescription() {
        return getKeyBinding().getDescription();
    }

    default int getKey() {
        return getKeyBinding().getKeyCode();
    }

    default void onKeyBindingChange(int newKey) {

    }

}
