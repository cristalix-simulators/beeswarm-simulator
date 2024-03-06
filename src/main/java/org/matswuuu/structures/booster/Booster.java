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

    private Booster(int[] loc, String channel, Field.FieldColor color) {
        super(loc, channel, 60 * 60);
        this.color = color;
    }
}
