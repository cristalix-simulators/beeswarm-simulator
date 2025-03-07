package dev.matswuuu.beeswarm.handler.description;

import com.google.gson.JsonObject;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

public class EmptyDescriptionHandler implements JsonDescriptionHandler {

    @Override
    public Collection<String> getTargetKeys() {
        return List.of("null");
    }

    @Override
    public Collection<Class<?>> getTargets() {
        return List.of();
    }

    @Override
    public String getDescription(JsonObject jsonObject) {
        return "";
    }

    @Override
    public List<String> getListDescription(JsonObject jsonObject) {
        return List.of();
    }

}
