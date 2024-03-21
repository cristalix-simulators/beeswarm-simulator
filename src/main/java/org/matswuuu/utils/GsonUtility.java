package org.matswuuu.utils;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.user.Stats;
import org.reflections.Reflections;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@UtilityClass
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GsonUtility {
    Map<String, Class<?>> adapters = new HashMap<>();
    Gson gson;

    static  {
        val reflections = new Reflections("org.matswuuu");
        val builder = new GsonBuilder()
                .registerTypeAdapter(new TypeToken<EnumMap<Stats, Double>>(){}.getType(), new ShopItem.BuffsDeserializer());

        val deserializers = reflections.getTypesAnnotatedWith(GsonDeserializer.class);
        for (val c : deserializers) {
            val annotation = c.getAnnotation(GsonDeserializer.class);

            try {
                val clazz = annotation.clazz();
                val adapter = c.getDeclaredConstructor().newInstance();

                val files = annotation.files();
                for (val f : files)
                    adapters.put(f, clazz);

                builder.registerTypeAdapter(clazz, adapter);
            } catch (InstantiationException | InvocationTargetException | NoSuchMethodException |
                     IllegalAccessException ignore) {}
        }

        gson = builder.create();
    }

    public <K, V> Map<K, V> getGson(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }

    public <T> T getGson(JsonElement json, Class<T> tClass) {
        return gson.fromJson(json, tClass);
    }

    @SuppressWarnings("unchecked")
    public <T> T getGson(JsonElement json, String string) {
        return (T) gson.fromJson(json, adapters.get(string));
    }

    public JsonArray getGsonArray(File file) {
        Bukkit.getLogger().info("§dfile initialization: " + file.getName());

        try (val is = new FileInputStream(file)) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);

            return gson.fromJson(json, JsonArray.class);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public JsonArray getGsonArray(String fileName) {
        return getGsonArray(new File(CONFIG_PATH, fileName));
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getGsonList(File file) {
        val name = file.getName().replace(".json", "");
        val type = adapters.get(name);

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