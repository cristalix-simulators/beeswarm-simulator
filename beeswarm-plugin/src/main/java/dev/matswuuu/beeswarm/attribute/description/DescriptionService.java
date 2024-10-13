package dev.matswuuu.beeswarm.attribute.description;

import dev.matswuuu.beeswarm.attribute.JsonService;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.experimental.FieldDefaults;
import org.reflections.Reflections;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class DescriptionService {

    Map<String, Describable> describableMap = new HashMap<>();
    JsonService jsonService;

    private String getKeyByClass(Class<?> clazz) {
        return clazz.getCanonicalName();
    }

    @SneakyThrows
    @PostConstruct
    public void init() {
        var reflections = new Reflections("dev.matswuuu.beeswarm");

        for (var clazz : reflections.getTypesAnnotatedWith(Described.class)) {
            var annotation = clazz.getAnnotation(Described.class);
            var describable = (Describable) clazz.getConstructor().newInstance();

            var key = annotation.key();
            if (!key.isEmpty())
                describableMap.put(key, describable);

            var describingClass = annotation.clazz();
            if (describingClass != Object.class)
                describableMap.put(getKeyByClass(describingClass), describable);
        }
    }

    public String getI18nDescription(String jsonKey) {
        var key = getKeyByClass(jsonService.getJsonClass(jsonKey));
        var json = jsonService.getJson(jsonKey);
        return describableMap.get(key).getI18nDescription(json);
    }

    public String getI18nDescription(String describableKey, String jsonKey) {
        var json = jsonService.getJson(jsonKey);
        return describableMap.get(describableKey).getI18nDescription(json);
    }

}
