package dev.matswuuu.beeswarm.mod.screen.settings;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.beeswarm.mod.service.configuration.ConfigurationService;
import dev.matswuuu.beeswarm.mod.input.bind.overlay.bottomright.BottomRightBind;
import dev.matswuuu.beeswarm.mod.element.hud.bind.BottomRightBindElement;
import dev.matswuuu.beeswarm.mod.screen.settings.option.BooleanSettingsOption;
import dev.matswuuu.beeswarm.mod.screen.settings.option.ListSettingsOption;
import dev.matswuuu.beeswarm.mod.screen.settings.option.SettingsOption;
import dev.matswuuu.sprukkit.mod.annotations.AutowiredBean;
import dev.matswuuu.sprukkit.mod.event.EventExecutor;
import dev.matswuuu.sprukkit.mod.event.EventManager;
import dev.matswuuu.sprukkit.mod.event.mod.ModDisabledEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModInitializedEvent;
import dev.matswuuu.sprukkit.mod.event.mod.ModPreInitializedEvent;
import dev.matswuuu.sprukkit.mod.module.BeanInjector;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.lwjgl.input.Keyboard;
import ru.cristalix.enginex.utils.JsonUtils;

import java.util.ArrayList;
import java.util.List;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsService implements Manager, BottomRightBind {

    @AutowiredBean
    ConfigurationService configurationService;

    @Getter
    BottomRightBindElement element =
            new BottomRightBindElement(0, Keyboard.KEY_Y, I18N.BEESWARM_HUD_SETTINGS);
    List<SettingsOption<?>> options = new ArrayList<>();

    @NonFinal
    JsonObject settingsValuesJson;

    private void loadSettingsValues() {
        val configurationJson = configurationService.getJson();

        if (!configurationJson.has("settings"))
            configurationJson.add("settings", new JsonObject());

        settingsValuesJson = configurationJson.getAsJsonObject("settings");
    }

    private SettingsOption<?> createOption(int category, String key, JsonElement jsonElement) {
        if (jsonElement instanceof JsonPrimitive) {
            val primitive = jsonElement.getAsJsonPrimitive();
            if (primitive.isBoolean()) return new BooleanSettingsOption(category, key);
        } else if (jsonElement instanceof JsonArray) {
            val array = jsonElement.getAsJsonArray().asList().stream()
                    .map(JsonElement::getAsString)
                    .toArray(String[]::new);
            return new ListSettingsOption(category, key, array);
        }

        throw new IllegalArgumentException("Unexpected value " + jsonElement);
    }

    private JsonPrimitive getDefaultValue(JsonElement jsonElement) {
        if (jsonElement instanceof JsonPrimitive) {
            val primitive = jsonElement.getAsJsonPrimitive();
            if (primitive.isBoolean()) return primitive;
        } else if (jsonElement instanceof JsonArray) {
            val list = jsonElement.getAsJsonArray().asList();
            return list.get(list.size() - 1).getAsJsonPrimitive();
        }

        throw new IllegalArgumentException("Unexpected value " + jsonElement);
    }

    private void createOptions() {
        JsonArray settingsJson = JsonUtils.loadFromResources("/settings.json");

        var i = 0;
        for (val object : settingsJson) {
            for (val e : object.getAsJsonObject().entrySet()) {
                val key = e.getKey();
                val defaultValue = e.getValue();
                val option = createOption(i, key, defaultValue);

                val value = settingsValuesJson.get(key);
                if (value == null) option.setValue(getDefaultValue(defaultValue));
                else option.setValue(value.getAsJsonPrimitive());

                options.add(option);
            }

            i++;
        }
    }

    @Override
    public void initialize() {
        loadSettingsValues();
        createOptions();
    }

    @Override
    public void disable() {
        for (val option : options)
            settingsValuesJson.add(option.getKey(), option.getValue());
    }

    @Override
    public void onPress() {
        new SettingsScreen(getKey(), options).open();
    }

    private JsonPrimitive getValue(String key) {
        return settingsValuesJson.has(key) ?
                settingsValuesJson.getAsJsonPrimitive(key) : null;
    }

    public void setValue(String key, JsonPrimitive value) {
        settingsValuesJson.add(key, value);
    }

    public boolean getBoolean(String key) {
        val value = getValue(key);
        return value != null && value.getAsBoolean();
    }

}
