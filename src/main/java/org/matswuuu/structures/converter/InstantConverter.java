package org.matswuuu.structures.converter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.booster.Booster;

import java.lang.reflect.Type;
import java.util.UUID;

@Getter
public class InstantConverter extends Structure {
    public InstantConverter(int[] loc) {
        super("bss:press_converter", loc, 15 * 60);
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
