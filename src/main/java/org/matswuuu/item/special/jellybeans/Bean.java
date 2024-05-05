package org.matswuuu.item.special.jellybeans;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.matswuuu.effect.Effect;
import org.matswuuu.token.PublicToken;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class Bean extends PublicToken implements Effect {

    String effectName;
    Map<Stats, Double> buffs;
    double duration = 30;
    int max = 1;

    @Setter
    @NonFinal
    UUID ownerUuid;

    public Bean(String name, Map<Stats, Double> buffs) {
        super(name, 5, TimeUnit.SECONDS);
        this.buffs = buffs;
        this.effectName = name;
    }

    @GsonDeserializer(clazz = Bean.class, files = {"bean"})
    public static class Deserializer implements JsonDeserializer<Bean> {

        @Override
        public Bean deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            return new Bean(name, buffs);
        }

    }

}
