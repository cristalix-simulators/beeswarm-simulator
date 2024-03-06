package org.matswuuu.field;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.annotations.Manager;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.WorldsManager;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.structures.converter.InstantConverter;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Field {
    final String name;
    final String localizedName;
    final FieldColor fieldColor;
    final LocationWorld world;
    final int[] pos1;
    final int[] pos2;
    final int value;
    final TreeMap<Double, FlowerColor> colors;

    @Setter
    Set<FlowerBlock> area;

    public enum FieldColor {
        RED, BLUE, OTHER
    }

    @Getter
    @AllArgsConstructor
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        int[] ids;
    }

    @RequiredArgsConstructor
    public static class Deserializer implements JsonDeserializer<Field> {
        private final WorldsManager worldsManager;

        @Override
        public Field deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();
            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val fieldColor = FieldColor.valueOf(
                    jsonObject.get("fieldColor").getAsString());
            val world = worldsManager.getLocationWorld(
                    jsonObject.get("world").getAsString());
            int[] pos1 = context.deserialize(
                    jsonObject.get("pos1").getAsJsonArray(), int[].class);
            int[] pos2 = context.deserialize(
                    jsonObject.get("pos2").getAsJsonArray(), int[].class);
            val value = jsonObject.get("value").getAsInt();
            val colors = new TreeMap<Double, FlowerColor>();
            jsonObject.get("colors").getAsJsonObject().entrySet().forEach(e ->
                    colors.put(e.getValue().getAsDouble(), FlowerColor.valueOf(e.getKey())));

            return new Field(name, localizedName, fieldColor, world, pos1, pos2, value, colors);
        }
    }
}
