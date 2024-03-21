package org.matswuuu.hive.bee.abilities.bomb;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractBoostAbility;
import org.matswuuu.user.Stats;

import java.lang.reflect.Type;
import java.util.Map;

public class Bomb extends AbstractBoostAbility {
    public Bomb() {
        super("bomb", "бомба", AbilityType.POLLEN, 5, 10, Map.of(Stats.BOMB_POLLEN, 0.25));
    }

    @GsonDeserializer(clazz = Bomb.class, files = {"bomb"})
    public static class Deserializer implements JsonDeserializer<Bomb> {
        @Override
        public Bomb deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            return new Bomb();
        }
    }
}
