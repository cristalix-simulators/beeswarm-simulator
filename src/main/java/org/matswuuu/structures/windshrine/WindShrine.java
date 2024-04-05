package org.matswuuu.structures.windshrine;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.Getter;
import lombok.val;
import org.matswuuu.structures.Structure;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.util.UtilTime;

import java.lang.reflect.Type;
import java.util.concurrent.TimeUnit;

@Getter
public class WindShrine extends Structure {
    private WindShrine(int[] loc) {
        super(loc, 1, TimeUnit.HOURS);
    }

    @GsonDeserializer(clazz = WindShrine.class, files = {"windShrine"})
    public static class Deserializer implements JsonDeserializer<WindShrine> {
        @Override
        public WindShrine deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            int[] loc = context.deserialize(jsonObject.get("loc"), int[].class);

            return new WindShrine(loc);
        }
    }
}
