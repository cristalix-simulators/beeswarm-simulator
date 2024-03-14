package org.matswuuu.structures.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.field.Field;
import org.matswuuu.item.shopitem.tool.Tool;
import org.matswuuu.structures.Structure;

import java.lang.reflect.Type;


@Getter
public class Booster extends Structure {
    private final Field.FieldColor color;

    Booster(int[] loc, Field.FieldColor color) {
        super("bss:press_booster", loc, 60 * 60);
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
