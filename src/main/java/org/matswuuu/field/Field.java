package org.matswuuu.field;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Field {
    final Map<UUID, Double> boostPercent = new HashMap<>();

    final String name;
    final String localizedName;
    final FieldColor fieldColor;
    final String world;
    final int[] pos1;
    final int[] pos2;
    final int value;
    final TreeMap<Double, FlowerColor> colors;
    final List<String> mobs;

    @Setter
    Set<FlowerBlock> area;

    public enum FieldColor {
        RED, BLUE, OTHER
    }

    @Getter
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(new int[]{0, 1, 2, 3, 4}),
        BLUE(new int[]{5, 6, 7, 8, 9}),
        WHITE(new int[]{10, 11, 12, 13, 14});

        int[] ids;
    }

    @GsonDeserializer(clazz = Field.class, files = {"fields"})
    public static class Deserializer implements JsonDeserializer<Field> {
        @Override
        public Field deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val fieldColor = FieldColor.valueOf(
                    jsonObject.get("fieldColor").getAsString());
            val world = jsonObject.get("world").getAsString();
            int[] pos1 = context.deserialize(
                    jsonObject.get("pos1").getAsJsonArray(), int[].class);
            int[] pos2 = context.deserialize(
                    jsonObject.get("pos2").getAsJsonArray(), int[].class);
            val value = jsonObject.get("value").getAsInt();
            val colors = new TreeMap<Double, FlowerColor>();
            val colorsJson = jsonObject.get("colors").getAsJsonObject().entrySet();

            for (val e : colorsJson)
                colors.put(e.getValue().getAsDouble(), FlowerColor.valueOf(e.getKey()));

            List<String> mobs = jsonObject.has("mobs") ?
                context.deserialize(jsonObject.get("mobs"), List.class) :
                new ArrayList<>();

            return new Field(name, localizedName, fieldColor, world, pos1, pos2, value, colors, mobs);
        }
    }
}
