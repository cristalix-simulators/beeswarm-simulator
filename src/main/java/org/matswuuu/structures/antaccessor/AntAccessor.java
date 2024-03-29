package org.matswuuu.structures.antaccessor;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.structures.Structure;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;


@Getter
public class AntAccessor extends Structure {
    private AntAccessor(int[] loc) {
        super(loc, 1);
    }

    @GsonDeserializer(clazz = AntAccessor.class, files = {"antAccessor"})
    public static class Deserializer implements JsonDeserializer<AntAccessor> {
        @Override
        public AntAccessor deserialize(JsonElement json, Type type,
                                       JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new AntAccessor(loc);
        }
    }
}
