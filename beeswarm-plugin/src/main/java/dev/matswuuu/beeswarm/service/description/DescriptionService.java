package dev.matswuuu.beeswarm.service.description;

import com.google.gson.JsonObject;

import java.util.Collection;
import java.util.List;

public interface DescriptionService {

    default Collection<String> getTargetKeys() {
        return getTargets().stream()
                .map(Class::getCanonicalName)
                .toList();
    }

    Collection<Class<?>> getTargets();

    default String getDescription(JsonObject jsonObject) {
        return "null";
    }

    default List<String> getListDescription(JsonObject jsonObject) {
        return List.of(getDescription(jsonObject));
    }

}
