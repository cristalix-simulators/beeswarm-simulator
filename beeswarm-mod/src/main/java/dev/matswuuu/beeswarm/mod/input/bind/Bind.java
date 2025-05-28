package dev.matswuuu.beeswarm.mod.input.bind;

import dev.xdark.clientapi.settings.KeyBinding;

public interface Bind {

    String CATEGORY = "Настройки BeeSwarm";

    String getId();

    KeyBinding buildKeyBinding();

    void onPress();

    default String getDescription() {
        return buildKeyBinding().getDescription();
    }

    default int getKey() {
        return buildKeyBinding().getKeyCode();
    }

    default int getDefaultKey() {
        return buildKeyBinding().getKeyCodeDefault();
    }

    default void onKeyBindingChange(int newKey) {

    }

}
