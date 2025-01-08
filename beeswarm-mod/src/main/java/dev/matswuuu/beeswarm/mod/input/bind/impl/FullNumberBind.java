package dev.matswuuu.beeswarm.mod.input.bind.impl;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.element.text.NumericText;
import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import dev.matswuuu.beeswarm.mod.screen.settings.SettingsService;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.Enginex;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FullNumberBind implements Manager, Bind {

    private static final String KEY = "show-full-numbers";

    @AutowiredBean
    BindManager bindManager;
    @AutowiredBean
    SettingsService settingsService;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPre.class, event -> {
            val key = bindManager.getKey(this);
            NumericText.keyDown = settingsService.getBoolean(KEY) || Keyboard.isKeyDown(key);
        });
    }

    @Override
    public KeyBinding getKeyBinding() {
        return KeyBinding.Builder.builder()
                .keyCode(Keyboard.KEY_J)
                .category(Bind.CATEGORY)
                .description(I18N.BEESWARM_MOD_SETTINGS_OPTIONS_SHOW_FULL_NUMBERS_DESCRIPTION)
                .build();
    }

    @Override
    public void onPress() {
    }

}
