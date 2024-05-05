package org.matswuuu.field;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.*;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.*;

@Getter
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Field {

    Map<UUID, Double> boostPercent = new HashMap<>();
    String name;
    String localizedName;
    FieldColor fieldColor;
    String world;
    int[] pos1;
    int[] pos2;
    int value;
    TreeMap<Double, FlowerColor> colors;
    List<String> mobs;

    @Setter
    @NonFinal
    List<FlowerBlock> area;

    public Location getMid() {
        val x = (pos1[0] + pos2[0]) / 2;
        val z = (pos1[2] + pos2[2]) / 2;

        return new Location(Bukkit.getWorld(world), x, pos1[1], z);
    }

    public FlowerBlock getRandomFlowerBlock() {
        val random = new Random();
        return area.get(random.nextInt(area.size()));
    }

    public enum FieldColor {
        RED,
        BLUE,
        WHITE,
        INFINITY
    }

    @Getter
    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
    public enum FlowerColor {
        RED(0, 1, 2, 3, 4),
        BLUE(5, 6, 7, 8, 9),
        WHITE(10, 11, 12, 13, 14),
        ANY();

        int[] ids;

        FlowerColor(int... ids) {
            this.ids = ids;
        }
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
                    GsonUtility.getGsonList(jsonObject.get("mobs"), List.class) :
                    new ArrayList<>();

            return new Field(name, localizedName, fieldColor, world, pos1, pos2, value, colors, mobs);
        }

    }

}
