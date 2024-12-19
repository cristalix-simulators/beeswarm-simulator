package dev.matswuuu.beeswarm.utils;

import dev.matswuuu.beeswarm.user.data.User;
import lombok.experimental.UtilityClass;

import java.util.Map;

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

}
