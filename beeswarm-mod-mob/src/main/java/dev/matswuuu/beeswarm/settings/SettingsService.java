package dev.matswuuu.beeswarm.settings;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.matswuuu.beeswarm.I18N;
import dev.matswuuu.sprukkit.mod.annotations.component.Component;
import dev.matswuuu.sprukkit.mod.modtransfer.ModTransferManager;
import dev.matswuuu.sprukkit.mod.module.Manager;
import gg.cristalix.enginex.element.selector.Toggle;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;

import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SettingsService implements Manager {

    Map<String, JsonElement> options = new HashMap<>();

    public void updateValue(String key, JsonElement value) {
        options.put(key, value);
    }

    public JsonPrimitive getValue(String key) {
        return options.containsKey(key) ?
                options.get(key).getAsJsonPrimitive() : null;
    }

    public boolean getBoolean(String key) {
        val value = getValue(key);
        return value != null && value.getAsBoolean();
    }

    public int getInt(String key) {
        val value = getValue(key);
        return value == null ? 0 : value.getAsInt();
    }

}
