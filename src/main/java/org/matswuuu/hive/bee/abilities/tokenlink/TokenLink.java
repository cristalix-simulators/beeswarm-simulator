package org.matswuuu.hive.bee.abilities.tokenlink;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.utils.annotations.GsonDeserializer;
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.hive.bee.abilities.bomb.Bomb;

import java.lang.reflect.Type;

public class TokenLink extends AbstractAbility {
    public TokenLink(String name, String localizedName, double duration) {
        super(name, localizedName, AbilityType.OTHER, duration);
    }

    @GsonDeserializer(clazz = Bomb.class, files = {"tokenLink"})
    public static class Deserializer implements JsonDeserializer<TokenLink> {
        @Override
        public TokenLink deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val duration = jsonObject.get("duration").getAsDouble();

            return new TokenLink(name, localizedName, duration);
        }
    }
}
