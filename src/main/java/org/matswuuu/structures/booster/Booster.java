package org.matswuuu.structures.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;


@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Booster extends Structure {
    Field.FieldColor color;

    private Booster(int[] loc, Field.FieldColor color) {
        super(loc, 60 * 60);
        this.color = color;
    }

    @GsonDeserializer(clazz = Booster.class, files = {"booster"})
    public static class Deserializer implements JsonDeserializer<Booster> {
        @Override
        public Booster deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);
            val color = Field.FieldColor.valueOf(
                    jsonObject.get("color").getAsString());

            return new Booster(loc, color);
        }
    }
}
