package org.matswuuu.injection;

import com.google.gson.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.bukkit.Bukkit;
import org.matswuuu.BeeSwarmPlugin;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.Pair;
import org.matswuuu.utils.annotations.GsonSerializer;
import org.matswuuu.utils.annotations.JsonCache;
import org.reflections.Reflections;
import org.reflections.scanners.SubTypesScanner;
import ru.cristalix.core.GlobalSerializers;

import java.io.File;
import java.lang.reflect.ParameterizedType;
import java.util.*;

import static org.matswuuu.BeeSwarmPlugin.CONFIG_PATH;

@Slf4j
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class GsonManager {

    @Getter
    Map<String, Pair<JsonObject, Class<?>>> jsonCache = new HashMap<>();
    Reflections reflections = new Reflections("org.matswuuu");
    Reflections objectReflections = new Reflections("org.matswuuu", new SubTypesScanner(false));

    @SneakyThrows
    @SuppressWarnings("all")
    public void registerTypeAdapters() {
        for (var c : reflections.getTypesAnnotatedWith(GsonSerializer.class)) {
            var adapter = c.getDeclaredConstructor().newInstance();

            for (var genericInterface : c.getGenericInterfaces()) {
                if (!(genericInterface instanceof ParameterizedType type)) continue;

                var genericTypes = type.getActualTypeArguments();
                for (var genericType : genericTypes) {
                    log.info(STR."§aRegistreting Gson Adapter \{genericType}");

                    GlobalSerializers.configure(builder ->
                            builder.registerTypeAdapter(genericType, adapter));
                }
            }
        }
    }

    public void loadCacheJson(File file, Class<?> type) {
        Bukkit.getLogger().info(STR."§9Json cache initialization: \{file.getName()}");

        var map = new HashMap<String, Pair<JsonObject, Class<?>>>();
        for (var j : GsonUtility.getGsonArray(file)) {
            var obj = j.getAsJsonObject();
            map.put(obj.get("name").getAsString(), new Pair<>(obj, type));
        }

        jsonCache.putAll(map);
    }

    public void loadCacheJson(String fileName, Class<?> type) {
        loadCacheJson(new File(CONFIG_PATH, fileName), type);
    }

    public Pair<JsonObject, Class<?>> getCacheJson(String name) {
        return jsonCache.get(name);
    }

    public <T> T getGson(JsonElement json, Class<T> type) {
        return GlobalSerializers.fromJson(json, type);
    }

    public <T> T getGson(File file, Class<T> type) {
        return GlobalSerializers.fromJson(GsonUtility.readJson(file), type);
    }

    public <T> T getGson(String fileName, Class<T> type) {
        return GlobalSerializers.fromJson(GsonUtility.readJson(
                new File(CONFIG_PATH, fileName)), type);
    }

    public <T> List<T> getGsonList(File file, Class<T> type) {
        var list = new ArrayList<T>();
        for (var j : GsonUtility.getGsonArray(file))
            list.add(getGson(j, type));

        return list;
    }

    public <T> List<T> getGsonList(String filePath, Class<T> type) {
        return getGsonList(new File(CONFIG_PATH, filePath), type);
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> getGsonList(File file) {
        var fileName = file.getName().replace(".json", "").toLowerCase();
        for (var c : objectReflections.getSubTypesOf(Object.class)) {
            if (c.getSimpleName().toLowerCase().equals(fileName))
                return (List<T>) getGsonList(file, c);
        }

        throw new RuntimeException("No class was found for file '" + fileName + "'");
    }

    private File getFile(String path) {
        var files = FileUtils.listFiles(new File(BeeSwarmPlugin.CONFIG_PATH), new String[]{"json"}, true);
        return files.stream()
                .filter(f -> f.getName().contains(path))
                .findFirst()
                .orElseThrow();
    }

    public void loadJsonCache() {
        for (var c : reflections.getTypesAnnotatedWith(JsonCache.class)) {
            var annotation = c.getAnnotation(JsonCache.class);
            var files = annotation.files();

            for (var file : files)
                loadCacheJson(getFile(file), c);
        }
    }

}
