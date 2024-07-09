package org.matswuuu.utils;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.reflect.TypeToken;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.matswuuu.user.data.Stats;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.matswuuu.BeeSwarmPlugin.CONFIG_PATH;

@UtilityClass
public class GsonUtility {

    private final Gson gson = new Gson();

    public String readJson(File file) {
        if (!file.exists()) throw new RuntimeException(STR."File not found: \{file.getAbsolutePath()}");

        try (var is = new FileInputStream(file)) {
            return IOUtils.toString(is, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public JsonObject readJsonObject(File file) {
        var stringJson = readJson(file);
        return gson.fromJson(stringJson, JsonObject.class);
    }

    public JsonObject readJsonObject(String fileName) {
        return readJsonObject(new File(CONFIG_PATH, fileName));
    }

    public JsonArray readJsonArray(File file) {
        var stringJson = readJson(file);
        return gson.fromJson(stringJson, JsonArray.class);
    }

    public JsonArray readJsonArray(String fileName) {
        return readJsonArray(new File(CONFIG_PATH, fileName));
    }

    public <T> T getGson(JsonElement json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    public JsonArray getGsonArray(File file) {
        return gson.fromJson(GsonUtility.readJson(file), JsonArray.class);
    }

    public JsonArray getGsonArray(String fileName) {
        return getGsonArray(new File(CONFIG_PATH, fileName));
    }

    public <K, V> Map<K, V> getGsonMap(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }

    public <K> List<K> getGsonList(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }

    public Map<Stats, Double> getBuffsMap(JsonElement json) {
        var buffs = new EnumMap<Stats, Double>(Stats.class);
        if (json == null) return buffs;

        for (var s : json.getAsJsonObject().entrySet())
            buffs.put(Stats.valueOf(s.getKey()), s.getValue().getAsDouble());

        return buffs;
    }

    public JsonObject fromBuffsMap(Map<Stats, Double> map) {
        var jsonObject = new JsonObject();

        for (var e : map.entrySet())
            jsonObject.addProperty(e.getKey().toString(), e.getValue());

        return jsonObject;
    }

    public Map<String, Integer> getItemMap(JsonElement json) {
        Map<String, Integer> shopCost = GsonUtility.getGsonMap(json,
                new TypeToken<Map<String, Integer>>(){}.getType());
        return shopCost == null ? new HashMap<>() : shopCost;
    }

    public JsonObject fromItemMap(Map<String, Integer> map) {
        var jsonObject = new JsonObject();
        for (var e : map.entrySet())
            jsonObject.addProperty(e.getKey(), e.getValue());
        return jsonObject;
    }

}
