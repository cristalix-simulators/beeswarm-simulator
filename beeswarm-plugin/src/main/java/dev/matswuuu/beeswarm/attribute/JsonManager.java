package dev.matswuuu.beeswarm.attribute;

import com.google.gson.JsonObject;

public interface JsonManager {

    JsonObject getJson(String key);

    Class<?> getJsonClass(String key);

}
