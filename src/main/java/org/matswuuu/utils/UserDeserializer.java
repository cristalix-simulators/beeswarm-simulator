package org.matswuuu.utils;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import org.matswuuu.user.User;

import java.lang.reflect.Type;

public interface UserDeserializer<T> extends JsonDeserializer<T> {
    T deserialize(User user, JsonElement jsonElement, Type type, JsonDeserializationContext context) throws JsonParseException;
}
