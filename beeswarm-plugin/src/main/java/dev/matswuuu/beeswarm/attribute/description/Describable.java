package dev.matswuuu.beeswarm.attribute.description;

import com.google.gson.JsonObject;

public interface Describable {

    String getI18nDescription(JsonObject jsonObject);

}
