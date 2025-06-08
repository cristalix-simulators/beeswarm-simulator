package dev.matswuuu.beeswarm.mod.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.service.configuration.ConfigurationService;

import dev.matswuuu.beeswarm.mod.settings.option.DropDownSettingsOption;
import dev.matswuuu.beeswarm.mod.settings.option.SettingsOption;
import dev.matswuuu.beeswarm.mod.settings.option.ToggleSettingsOption;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.element.selector.Toggle;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsService implements Manager {

    @Getter
    Map<String, SettingsOption> options = new LinkedHashMap<>();
    ConfigurationService configurationService;

    @NonFinal
    JsonObject settingsValuesJson = new JsonObject();

    private void registerOption(SettingsOption option) {
        options.put(option.getName(), option);
    }
    
    private void createOptions() {
        val particlesNames = Arrays.asList(
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_ALL,
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_LESS,
                I18N.BEESWARM_MOD_SETTINGS_PARTICLES_NO
        );

        val options = Arrays.asList(
                new ToggleSettingsOption(SettingsOption.HIDE_PLAYERS, Toggle.Status.OFF),
                new ToggleSettingsOption(SettingsOption.HIDE_AMULETS, Toggle.Status.OFF),
                new ToggleSettingsOption(SettingsOption.HIDE_BEES, Toggle.Status.OFF),
                new ToggleSettingsOption(SettingsOption.SHOW_FULL_NUMBERS, Toggle.Status.OFF),
                new ToggleSettingsOption(SettingsOption.SHOW_BEES_LEVEL, Toggle.Status.ON),
//                new ToggleSettingsOption(SettingsOption.MERGE_CHATS, Toggle.Status.ON),

                new ToggleSettingsOption(SettingsOption.ENABLE_CURSOR_MESSAGE, Toggle.Status.ON),
                new ToggleSettingsOption(SettingsOption.ENABLE_REWARD_SCREEN, Toggle.Status.ON),
                new ToggleSettingsOption(SettingsOption.ENABLE_POLLEN_TEXT, Toggle.Status.ON),
                new ToggleSettingsOption(SettingsOption.ENABLE_MOB_DAMAGE_TEXT, Toggle.Status.ON),
                new ToggleSettingsOption(SettingsOption.ENABLE_TOKEN_COLLECT_ANIMATION, Toggle.Status.ON),
                new ToggleSettingsOption(SettingsOption.ENABLE_OPEN_AND_CLOSE_SCREEN_ANIMATIONS, Toggle.Status.ON),

                new DropDownSettingsOption(SettingsOption.GUMDROPS_PARTICLES, particlesNames),
                new DropDownSettingsOption(SettingsOption.SPRINKLER_PARTICLES, particlesNames),
                new DropDownSettingsOption(SettingsOption.FIELD_BOOST_PARTICLES, particlesNames),
                new DropDownSettingsOption(SettingsOption.SEASON_PARTICLES, particlesNames),
                new DropDownSettingsOption(SettingsOption.BOMB_PARTICLES, particlesNames)
        );
        for (val option : options) {
            registerOption(option);
        }
    }

    private void loadSettingsValues() {
        val configurationJson = configurationService.getJson();

        if (!configurationJson.has("settings")) {
            configurationJson.add("settings", new JsonObject());
        }

        settingsValuesJson = configurationJson.getAsJsonObject("settings");
        for (val e : settingsValuesJson.entrySet()) {
            val option = options.get(e.getKey());
            if (option != null) {
                option.setValue(e.getValue());
            }
        }
    }

    @Override
    public void initialize() {
        createOptions();
        loadSettingsValues();
    }

    @Override
    public void disable() {
        for (val option : options.values()) {
            settingsValuesJson.add(option.getName(), option.getValue());
        }
    }

    public JsonPrimitive getValue(String key) {
        return settingsValuesJson.has(key) ?
                settingsValuesJson.getAsJsonPrimitive(key) : null;
    }

    public void setValue(String key, JsonElement value) {
        settingsValuesJson.add(key, value);
    }

    public boolean getBoolean(String key) {
        val value = getValue(key);
        return value != null && value.getAsBoolean();
    }

}
