package org.matswuuu.utils;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import lombok.Getter;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.user.Stats;
import org.reflections.Reflections;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static java.lang.StringTemplate.STR;
import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@UtilityClass
public class GsonUtility {

    private final Map<String, Class<?>> fileAdapters = new HashMap<>();
    @Getter
    private final Map<String, Pair<JsonObject, Class<?>>> jsonCache = new HashMap<>();
    private final Gson gson;

    static  {
        val reflections = new Reflections("org.matswuuu");
        val builder = new GsonBuilder();

        for (val c : reflections.getTypesAnnotatedWith(GsonDeserializer.class)) {
            val annotation = c.getAnnotation(GsonDeserializer.class);

            try {
                val clazz = annotation.clazz();
                val adapter = c.getDeclaredConstructor().newInstance();

                val files = annotation.files();
                for (val f : files)
                    fileAdapters.put(f, clazz);

                builder.registerTypeAdapter(clazz, adapter);
            } catch (InstantiationException | InvocationTargetException | NoSuchMethodException |
                     IllegalAccessException ignore) {}
        }

        gson = builder.create();
    }

    public void loadCacheJson(File file, Class<?> clazz) {
        Bukkit.getLogger().info(STR."§ajson cache initialization: \{file.getName()}");

        val map = new HashMap<String, Pair<JsonObject, Class<?>>>();
        for (val j : getGsonArray(file)) {
            val obj = j.getAsJsonObject();
            map.put(obj.get("name").getAsString(), new Pair<>(obj, clazz));
        }

        jsonCache.putAll(map);
    }

    public void loadCacheJson(String fileName, Class<?> clazz) {
        loadCacheJson(new File(CONFIG_PATH, fileName), clazz);
    }

    public void loadCacheJson(File file) {
        val clazz = fileAdapters.get(file.getName().replace(".json", ""));

        loadCacheJson(file, clazz);
    }

    public void loadCacheJson(String fileName) {
        loadCacheJson(new File(CONFIG_PATH, fileName));
    }

    public Pair<JsonObject, Class<?>> getCacheJson(String name) {
        return jsonCache.get(name);
    }

    public String readJson(File file) {
        Bukkit.getLogger().info(STR."§dfile initialization: \{file.getName()}");

        try (val is = new FileInputStream(file)) {
            return IOUtils.toString(is, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public JsonObject readJsonObject(File file) {
        val stringJson = readJson(file);
        return gson.fromJson(stringJson, JsonObject.class);
    }

    public JsonObject readJsonObject(String fileName) {
        return readJsonObject(new File(CONFIG_PATH, fileName));
    }

    public <K, V> Map<K, V> getGsonMap(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }

    public <T> T getGson(JsonElement json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    @SuppressWarnings("unchecked")
    public <T> T getGson(JsonElement json, String string) {
        return (T) gson.fromJson(json, fileAdapters.get(string));
    }

    public <T> T getGson(File file, Class<T> tClass) {
        return gson.fromJson(readJson(file), tClass);
    }

    public <K> List<K> getGsonList(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }

    public Map<Stats, Double> getBuffsMap(JsonElement json) {
        val buffs = new EnumMap<Stats, Double>(Stats.class);
        if (json == null) return buffs;

        val jsonObject = json.getAsJsonObject();

        for (val s : jsonObject.entrySet())
            buffs.put(Stats.valueOf(s.getKey()), s.getValue().getAsDouble());

        return buffs;
    }

    public Map<String, Integer> getItemMap(JsonElement json) {
        Map<String, Integer> shopCost = GsonUtility.getGsonMap(json,
                new TypeToken<Map<String, Integer>>(){}.getType());
        return shopCost == null ? new HashMap<>() : shopCost;
    }

    public Location getLocation(JsonElement json) {
        val jsonObject = json.getAsJsonObject();
        val world = Bukkit.getWorld(jsonObject.get("world").getAsString());
        val coordinates = GsonUtility.getGson(jsonObject.get("coordinates"), double[].class);

        return new Location(world, coordinates[0], coordinates[1], coordinates[2]);
    }

    public JsonArray getGsonArray(File file) {
        return gson.fromJson(readJson(file), JsonArray.class);
    }

    public JsonArray getGsonArray(String fileName) {
        return getGsonArray(new File(CONFIG_PATH, fileName));
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getGsonList(File file) {
        val name = file.getName().replace(".json", "");
        val type = fileAdapters.get(name);

        val list = new ArrayList<T>();
        val jsonArray = getGsonArray(file);

        for (val j : jsonArray)
            list.add((T) getGson(j, type));

        return list;
    }

    public <T> List<T> getGsonList(String fileName) {
        return getGsonList(new File(CONFIG_PATH, fileName));
    }

}