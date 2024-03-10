package org.matswuuu.utils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.reflect.TypeToken;
import com.google.inject.Guice;
import com.google.inject.Injector;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.experimental.UtilityClass;
import lombok.val;
import org.apache.commons.io.IOUtils;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.checkerframework.checker.units.qual.C;
import org.matswuuu.BeeSwarm;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.annotations.Manager;
import org.matswuuu.item.shopitem.ShopItem;
import org.matswuuu.item.shopitem.tool.Tool;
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
    Map<String, Type> adapters = new HashMap<>();
    Gson gson;

    static  {
        val reflections = new Reflections("org.matswuuu");
        val builder = new GsonBuilder()
                .registerTypeAdapter(new TypeToken<EnumMap<Stats, Double>>(){}.getType(), new ShopItem.BuffsDeserializer());

        reflections.getTypesAnnotatedWith(GsonDeserializer.class).forEach(c -> {
            val annotation = c.getAnnotation(GsonDeserializer.class);

            try {
                val clazz = annotation.clazz();
                val adapter = c.getDeclaredConstructor().newInstance();

                val files = annotation.files();
                val a = returnList(clazz);
                for (val f : files)
                    adapters.put(f, new TypeToken<clazz>(){}.getType());

                builder.registerTypeAdapter(clazz, adapter);
            } catch (InstantiationException | InvocationTargetException | NoSuchMethodException |
                     IllegalAccessException ignore) {}
        });

        gson = builder.create();
    }

    public <K, V> Map<K, V> getGson(String string, Type type) {
        return gson.fromJson(string, type);
    }

    public <K, V> Map<K, V> getGson(JsonElement json, Type type) {
        return gson.fromJson(json, type);
    }


    public static <T> TypeToken<List<T>> returnList(Class<T> listItemType) {
        return new TypeToken<>(){};
    }

    public <T> T getGson(String string, Class<T> tClass) {
        return gson.fromJson(string, tClass);
    }

    public <T> T getGson(JsonElement json, Class<T> tClass) {
        return gson.fromJson(json, tClass);
    }

    public <K> List<K> getGsonList(String json, Type type) {
        return gson.fromJson(json, type);
    }

    public <K> List<K> getGsonList(File file) {
        try (val is = new FileInputStream(file)) {
            val json = IOUtils.toString(is, StandardCharsets.UTF_8);
            val type = adapters.get(file.getName());

            return getGsonList(json, type);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}