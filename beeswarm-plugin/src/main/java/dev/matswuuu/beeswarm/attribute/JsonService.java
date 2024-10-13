package dev.matswuuu.beeswarm.attribute;

import com.google.gson.JsonObject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class JsonService {

    Set<JsonManager> jsonManagers;

    public JsonObject getJson(String key) {
        for (var manager : jsonManagers) {
            var json = manager.getJson(key);
            if (json != null) return json;
        }

        return null;
    }

    public Class<?> getJsonClass(String key) {
        for (var manager : jsonManagers) {
            var clazz = manager.getJsonClass(key);
            if (clazz != null) return clazz;
        }

        return null;
    }

}
