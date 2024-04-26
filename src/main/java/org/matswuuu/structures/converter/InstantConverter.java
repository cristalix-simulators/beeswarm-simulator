package org.matswuuu.structures.converter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

@Getter
public class InstantConverter extends Structure {

    private InstantConverter(int[] loc) {
        super(loc, 15, TimeUnit.SECONDS);
    }

    @GsonDeserializer(clazz = InstantConverter.class, files = {"instantConverter"})
    public static class Deserializer implements JsonDeserializer<InstantConverter> {

        @Override
        public InstantConverter deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new InstantConverter(loc);
        }

    }

}
