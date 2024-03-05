package org.matswuuu;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonReader;
import com.google.inject.Singleton;
import lombok.val;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.annotations.Manager;
import org.reflections.Reflections;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;

import static org.matswuuu.BeeSwarm.CONFIG_PATH;

@Manager
@Singleton
public final class GsonManager {
    private final Gson gson;

    public GsonManager() {
        val gsonBuilder = new GsonBuilder();

        val reflections = new Reflections("org.matswuuu");
        reflections.getTypesAnnotatedWith(ConfigDeserializer.class).forEach(c -> {
            try {
                val deserializer = c.newInstance();
                gsonBuilder.registerTypeAdapter(c, deserializer);
            } catch (InstantiationException | IllegalAccessException ignore) {}
        });

        gson = gsonBuilder.create();
    }

    public <T> T fromFile(String path, Class<T> clazz) {
        try {
            val file = new File(CONFIG_PATH, path);
            val reader = new JsonReader(new FileReader(file));
            return gson.fromJson(reader, clazz);
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T fromJson(JsonObject json, Class<T> clazz) {
        System.out.println(json.getClass());
        return gson.fromJson(json, clazz);
    }
}
