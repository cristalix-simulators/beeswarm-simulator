package dev.matswuuu.beeswarm.mod.input.bind.impl;

import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.input.bind.Bind;
import dev.matswuuu.beeswarm.mod.input.bind.BindManager;
import dev.matswuuu.beeswarm.mod.settings.SettingsService;

import dev.matswuuu.beeswarm.mod.utils.text.NumberTextFormatter;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import dev.xdark.clientapi.event.lifecycle.GameTickPre;
import dev.xdark.clientapi.settings.KeyBinding;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.lwjgl.input.Keyboard;
import gg.cristalix.enginex.Enginex;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class FullNumberBind implements Manager, Bind {

    private static final String KEY = "show-full-numbers";

    BindManager bindManager;
    SettingsService settingsService;

    @Override
    public void initialize() {
        Enginex.registerEvent(GameTickPre.class, event -> {
            val key = bindManager.getKey(this);
            NumberTextFormatter.keyDown =
                    settingsService.getBoolean(KEY) || Keyboard.isKeyDown(key);
        });
    }

    @Override
    public String getId() {
        return KEY;
    }

    @Override
    public KeyBinding buildKeyBinding() {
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
