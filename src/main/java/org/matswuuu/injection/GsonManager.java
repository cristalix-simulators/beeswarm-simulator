package org.matswuuu.injection;

import com.google.common.reflect.TypeToken;
import com.google.gson.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.GlobalSerializer;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.reflections.Reflections;
import ru.cristalix.core.GlobalSerializers;

import java.io.File;
import java.util.*;

import static org.matswuuu.BeeSwarmPlugin.CONFIG_PATH;

@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GsonManager {

    Map<String, Class<?>> fileAdapters = new HashMap<>();
    @Getter
    Map<String, Pair<JsonObject, Class<?>>> jsonCache = new HashMap<>();
    GsonBuilder gsonBuilder = new GsonBuilder();
    Reflections reflections = new Reflections("org.matswuuu");

    @NonFinal
    Gson gson;

    public void registerTypeAdapter(Object adapter) {
        val adapterClass = adapter.getClass();
        val annotation = adapterClass.getAnnotation(GsonDeserializer.class);
        val interfaces = Arrays.stream(adapterClass.getInterfaces()).toList();

        if (annotation == null && interfaces.contains(JsonDeserializer.class))
            throw new RuntimeException("@GsonDeserializer annotation is required");
        else if (annotation == null) return;

        val clazz = annotation.clazz();
        Bukkit.getLogger().info(STR."§aRegistreting Gson Adapter \{clazz.getName()}");

        for (val f : annotation.files())
            fileAdapters.put(f, clazz);

        gsonBuilder.registerTypeAdapter(clazz, adapter);
    }

    @SneakyThrows
    @SuppressWarnings("all")
    public void registerTypeAdapters() {
        for (val c : reflections.getTypesAnnotatedWith(GsonDeserializer.class)) {
            val interfaces = TypeToken.of(c).getTypes().interfaces();
            if (interfaces.contains(TypeToken.of(Manager.class))) continue;

            val adapter = c.getDeclaredConstructor().newInstance();
            registerTypeAdapter(adapter);
        }

        for (val c : reflections.getTypesAnnotatedWith(GlobalSerializer.class)) {
            val annotation = c.getAnnotation(GlobalSerializer.class);
            val adapter = c.getDeclaredConstructor().newInstance();

            GlobalSerializers.configure(builder ->
                    builder.registerTypeAdapter(annotation.clazz(), adapter));
        }
    }

    public void build() {
        gson = gsonBuilder.create();
    }

    public void loadCacheJson(File file, Class<?> clazz) {
        Bukkit.getLogger().info(STR."§9Json cache initialization: \{file.getName()}");

        val map = new HashMap<String, Pair<JsonObject, Class<?>>>();
        for (val j : GsonUtility.getGsonArray(file)) {
            val obj = j.getAsJsonObject();
            map.put(obj.get("name").getAsString(), new Pair<>(obj, clazz));
        }

        jsonCache.putAll(map);
    }

    public void loadCacheJson(String fileName, Class<?> clazz) {
        loadCacheJson(new File(CONFIG_PATH, fileName), clazz);
    }

    public void loadCacheJson(File... files) {
        for (val file : files) {
            val clazz = fileAdapters.get(file.getName().replace(".json", ""));
            loadCacheJson(file, clazz);
        }
    }

    public void loadCacheJson(String fileName) {
        loadCacheJson(new File(CONFIG_PATH, fileName));
    }

    public Pair<JsonObject, Class<?>> getCacheJson(String name) {
        return jsonCache.get(name);
    }

    public <T> T getGson(JsonElement json, Class<T> clazz) {
        return gson.fromJson(json, clazz);
    }

    @SuppressWarnings("unchecked")
    public <T> T getGson(JsonElement json, String string) {
        return (T) gson.fromJson(json, fileAdapters.get(string));
    }

    public <T> T getGson(File file, Class<T> tClass) {
        return gson.fromJson(GsonUtility.readJson(file), tClass);
    }

    public <T> T getGson(String fileName, Class<T> tClass) {
        return gson.fromJson(GsonUtility.readJson(new File(CONFIG_PATH, fileName)), tClass);
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getGsonList(File file) {
        val name = file.getName().replace(".json", "");
        val type = fileAdapters.get(name);

        val list = new ArrayList<T>();
        for (val j : GsonUtility.getGsonArray(file))
            list.add((T) getGson(j, type));

        return list;
    }

    public <T> List<T> getGsonList(String fileName) {
        return getGsonList(new File(CONFIG_PATH, fileName));
    }

}
