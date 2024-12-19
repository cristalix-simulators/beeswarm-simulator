package dev.matswuuu.beeswarm.service.json;

import com.google.gson.JsonObject;

public interface JsonManager {

    JsonObject getJson(String key);

    Class<?> getJsonClass(String key);

}
