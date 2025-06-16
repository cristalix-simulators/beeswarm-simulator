package dev.matswuuu.beeswarm.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.module.Manager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsServiceImpl implements Manager, SettingsService {

    Map<String, JsonElement> options = new HashMap<>();

    public void updateValue(String key, JsonElement value) {
        options.put(key, value);
    }

    public JsonPrimitive getValue(String key) {
        return options.containsKey(key) ?
                options.get(key).getAsJsonPrimitive() : null;
    }

    @Override
    public boolean getBoolean(String key) {
        val value = getValue(key);
        return value != null && value.getAsBoolean();
    }

    @Override
    public int getInt(String key) {
        val value = getValue(key);
        return value == null ? 0 : value.getAsInt();
    }

}
