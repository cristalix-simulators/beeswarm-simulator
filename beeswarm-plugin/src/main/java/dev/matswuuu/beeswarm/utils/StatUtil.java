package dev.matswuuu.beeswarm.utils;

import com.google.gson.JsonObject;
import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;

import java.util.Map;
import java.util.stream.Collectors;

@UtilityClass
public class StatUtil {

    public void merge(User user, String name, float value, int multiplier) {
        user.getStatMap().get(name).sum(value * multiplier);
    }

    public void merge(User user, String name, float value) {
        merge(user, name, value, 1);
    }

    public void merge(User user, Map<String, Float> map, int multiplier) {
        for (var e : map.entrySet())
            merge(user, e.getKey(), e.getValue(), multiplier);
    }

    public void merge(User user, Map<String, Float> map) {
        merge(user, map, 1);
    }

    public Map<String, Float> fromJson(JsonObject jsonObject) {
        return jsonObject.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, e -> e.getValue().getAsFloat()));
    }

}
