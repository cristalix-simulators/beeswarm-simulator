package org.matswuuu.structures.converter;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import lombok.val;
import me.func.mod.Anime;
import org.bukkit.entity.Player;
import org.matswuuu.annotations.ConfigDeserializer;
import org.matswuuu.events.PlayerListener;
import org.matswuuu.field.Field;
import org.matswuuu.structures.Structure;
import org.matswuuu.structures.Worlds;
import org.matswuuu.structures.booster.Booster;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import ru.cristalix.wada.util.ModTransfer;

import java.lang.reflect.Type;
import java.util.UUID;

public class InstantConverter extends Structure {

    private InstantConverter(int x, int y, int z) {
        super(x, y, z, "INSTANT_CONVERTER_" + UUID.randomUUID(), 15 * 60);
    }

    @ConfigDeserializer
    public static class Deserializer implements JsonDeserializer<InstantConverter> {
        @Override
        public InstantConverter deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) throws JsonParseException {
            val loc = json.getAsJsonArray();

            return new InstantConverter(loc.get(0).getAsInt(), loc.get(1).getAsInt(), loc.get(2).getAsInt());
        }
    }
}
