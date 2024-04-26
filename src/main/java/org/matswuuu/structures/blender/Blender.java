package org.matswuuu.structures.blender;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.structures.Structure;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

@Getter
public class Blender extends Structure {

    public Blender(int[] loc) {
        super(loc, 5, TimeUnit.SECONDS);
    }

    @GsonDeserializer(clazz = Blender.class, files = {"blender"})
    public static class Deserializer implements JsonDeserializer<Blender> {

        @Override
        public Blender deserialize(JsonElement json, Type type,
                                            JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new Blender(loc);
        }

    }

}
