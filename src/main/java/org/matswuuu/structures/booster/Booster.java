package org.matswuuu.structures.booster;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import lombok.Getter;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.field.Field;
import org.matswuuu.structures.LocationWorld;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.converter.InstantConverter;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Random;
import java.util.stream.Collectors;


@Getter
public class Booster extends Structure {
    private final Field.FieldColor color;

    private Booster(int x1, int y1, int z1, Field.FieldColor color) {
        super(x1, y1, z1, "BOOSTER_" + color.name(), 60 * 60);
        this.color = color;
    }

    @ConfigDeserializer
    public static class Deserializer implements JsonDeserializer<Booster> {
        @Override
        public Booster deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) throws JsonParseException {
            val jsonObject = json.getAsJsonObject();

            val loc = jsonObject.get("loc").getAsJsonArray();
            val color = Field.FieldColor.valueOf(
                    jsonObject.get("color").getAsString());

            return new Booster(loc.get(0).getAsInt(), loc.get(1).getAsInt(),
                    loc.get(2).getAsInt(), color);
        }
    }
}
