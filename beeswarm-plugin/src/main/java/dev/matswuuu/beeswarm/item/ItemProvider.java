package dev.matswuuu.beeswarm.item;

import com.google.gson.JsonObject;

import java.util.Map;

@FunctionalInterface
public interface ItemProvider {

    Map<String, Map.Entry<JsonObject, Class<?>>> getProperties();

}
