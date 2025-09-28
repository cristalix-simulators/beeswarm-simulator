package dev.matswuuu.beeswarm.utils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import dev.matswuuu.beeswarm.data.stat.Stat;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;
import ru.cristalix.core.GlobalSerializers;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@UtilityClass
public class StatUtil {

    public Stat merge(User user, String name, float value, int multiplier) {
        var stat = user.getStatMap().get(name);
        stat.sum(value * multiplier);
        return stat;
    }

    public void merge(User user, String name, float value) {
        merge(user, name, value, 1);
    }

    public void merge(User user, Map<String, Stat> map, int multiplier) {
        for (var e : map.entrySet()) {
            merge(user, e.getKey(), e.getValue().getValue(), multiplier);
        }
    }

    public Map<String, Stat> fromJson(JsonElement jsonElement) {
        try {
            if (jsonElement.isJsonObject()) {
                var statMap = new HashMap<String, Stat>();
                for (var e : jsonElement.getAsJsonObject().entrySet()) {
                    var key = e.getKey();
                    var value = e.getValue().getAsJsonObject();
                    var type = Stat.TYPE_MAP.get(value.get("type").getAsString());

                    var stat = GlobalSerializers.<Stat>fromJson(value, type);
                    stat.setName(key);
                    statMap.put(key, stat);
                }
                return statMap;
            } else if (jsonElement.isJsonArray()) {
                var statMap = new HashMap<String, Stat>();
                for (var j : jsonElement.getAsJsonArray()) {
                    var obj = j.getAsJsonObject().has("type") ?
                            j : j.getAsJsonObject().entrySet().iterator().next().getValue();

                    var type = Stat.TYPE_MAP.get(obj.getAsJsonObject().get("type").getAsString());
                    var stat = GlobalSerializers.<Stat>fromJson(obj, type);
                    statMap.put(stat.getName(), stat);
                }
                return statMap;
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid json element: %s".formatted(jsonElement), e);
        }


        throw new IllegalArgumentException("Invalid json element: %s".formatted(jsonElement));
    }

}
