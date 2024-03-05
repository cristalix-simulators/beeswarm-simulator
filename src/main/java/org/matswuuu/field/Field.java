package org.matswuuu.field;

import com.google.gson.*;
import com.google.inject.Inject;
import lombok.*;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.annotations.Manager;
import org.matswuuu.mob.Mob;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.WorldsManager;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@RequiredArgsConstructor
public class Field {
    private final String name;
    private final String localizedName;
    private final FieldColor fieldColor;
    private final LocationWorld worlds;
    private final int[] pos1;
    private final int[] pos2;
    private final int value;
    private final TreeMap<Integer, FlowerColor> colors;
    private final List<Mob> mobs;

    @Setter
    private Set<FlowerBlock> area;

    public enum FieldColor {
        RED,
        BLUE,
        OTHER
    }

    @Getter
    @AllArgsConstructor
    public enum FlowerColor {
        RED(new int[]{0, 1, 2}),
        BLUE(new int[]{3, 4, 5}),
        WHITE(new int[]{6, 7, 8});

        private final int[] ids;
    }

    @ConfigDeserializer
    public static class Deserializer implements JsonDeserializer<Field> {
        @Override
        public Field deserialize(JsonElement json, Type type,
                                 JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val fieldColor = Field.FieldColor.valueOf(
                    jsonObject.get("fieldColor").getAsString());

//            val world = worldsManager.getLocationWorld(
//                    jsonObject.get("world").getAsString());
            val value = jsonObject.get("value").getAsInt();

            val gson = new Gson();
            val pos1 = gson.fromJson(jsonObject.get("pos1").getAsJsonArray(), int[].class);
            val pos2 = gson.fromJson(jsonObject.get("pos2").getAsJsonArray(), int[].class);
            val colors = gson.fromJson(
                    jsonObject.get("colors").getAsJsonObject(), TreeMap.class);

            return new Field(name, localizedName, fieldColor, new LocationWorld("a", "a", 1, 1, 1, null), pos1, pos2, value, colors, new ArrayList<>());
        }
    }
}
