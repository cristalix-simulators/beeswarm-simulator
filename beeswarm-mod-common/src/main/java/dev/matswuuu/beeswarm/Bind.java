package dev.matswuuu.beeswarm;

import dev.xdark.clientapi.settings.KeyBinding;
import gg.cristalix.enginex.Enginex;
import lombok.val;
import org.lwjgl.input.Keyboard;

public interface Bind {

    String CATEGORY = "Настройки BeeSwarm";

    KeyBinding BATTLE_PASS_BIND = getKeyBinding(Keyboard.KEY_B, I18N.BEESWARM_HUD_BATTLE_PASS);
    KeyBinding DONATE_BIND = getKeyBinding(Keyboard.KEY_I, I18N.BEESWARM_HUD_DONATE);
    KeyBinding GLOSSARY_BIND = getKeyBinding(Keyboard.KEY_G, I18N.BEESWARM_HUD_GLOSSARY);
    KeyBinding TUTORIAL_BIND = getKeyBinding(Keyboard.KEY_U, I18N.BEESWARM_HUD_TUTORIAL);

    KeyBinding INVENTORY_BIND = getKeyBinding(Keyboard.KEY_E, I18N.BEESWARM_BIND_INVENTORY_SCREEN);
    KeyBinding WORLDS_BIND = getKeyBinding(Keyboard.KEY_1, I18N.BEESWARM_BIND_WORLD_SCREEN);
    KeyBinding QUESTS_BIND = getKeyBinding(Keyboard.KEY_2, I18N.BEESWARM_BIND_QUESTS_SCREEN);
    KeyBinding BADGES_BIND = getKeyBinding(Keyboard.KEY_3, I18N.BEESWARM_BIND_BADGES_SCREEN);
    KeyBinding SPRINKLER_BIND = getKeyBinding(Keyboard.KEY_4, I18N.BEESWARM_BIND_PLACE_SPRINKLER);

    KeyBinding FULL_NUMBER_BIND = getKeyBinding(Keyboard.KEY_J, I18N.BEESWARM_MOD_SETTINGS_OPTIONS_SHOW_FULL_NUMBERS_LOCALIZED_NAME);


    static KeyBinding getKeyBinding(int key, String description) {
        val registered = Enginex.getClientApi().settingsManager().getBindingByName(description);
        if (registered != null) return registered;

        return KeyBinding.Builder.builder()
                .keyCode(key)
                .category(CATEGORY)
                .description(description)
                .build();
    }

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
