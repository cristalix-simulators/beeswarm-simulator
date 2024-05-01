package org.matswuuu.hud.settings;

import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SettingsManager {

    SettingsScreen screen = new SettingsScreen();

    public void open() {

    }

}
