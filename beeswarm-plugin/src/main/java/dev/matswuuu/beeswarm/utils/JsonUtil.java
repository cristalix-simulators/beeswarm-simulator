package dev.matswuuu.beeswarm.utils;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import dev.matswuuu.beeswarm.user.data.Stats;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.EnumUtils;
import org.springframework.boot.json.JacksonJsonParser;
import org.springframework.core.ResolvableType;
import ru.cristalix.core.GlobalSerializers;

import java.io.IOException;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@UtilityClass
public class JsonUtil {

    static {
        GlobalSerializers.configure(gsonBuilder -> {
            var deserializer = new JsonDeserializer<Map<Stats, Double>>() {
                @Override
                public Map<Stats, Double> deserialize(JsonElement json, Type type,
                                                      JsonDeserializationContext context) throws JsonParseException {
                    var obj = json.getAsJsonObject();
                    return obj.entrySet().stream()
                            .collect(Collectors.toMap(e -> Stats.valueOf(e.getKey()), e -> e.getValue().getAsDouble()));
                }
            };
            gsonBuilder.registerTypeAdapter(new TypeToken<Map<Stats, Double>>(){}.getType(), deserializer);
        });
    }

    @SneakyThrows
    @SuppressWarnings("unchecked")
    public <T> T fromJson(Class<T> clazz, JsonObject jsonObject) {
        var constructor = Arrays.stream(clazz.getConstructors())
                .filter(c -> !c.isSynthetic())
                .findFirst()
                .orElse(null);
        if (constructor == null)
            throw new RuntimeException("No constructor found for class %s".formatted(clazz));

        var parameters = constructor.getParameters();

        var args = new Object[0];
        for (int i = 0; i < parameters.length; i++) {
            var element = jsonObject.get(parameters[i].getName());
            var type = ResolvableType.forConstructorParameter(constructor, i).getType();
            var arg = GlobalSerializers.fromJson(element, type);

            args = ArrayUtils.addAll(args, arg);
        }

        return (T) constructor.newInstance(args);
    }

}
