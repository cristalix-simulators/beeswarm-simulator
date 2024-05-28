package org.matswuuu.user.badge;

import com.google.gson.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.matswuuu.bear.quest.AbstractQuest;
import org.matswuuu.bear.quest.Quest;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.annotations.GlobalSerializer;

import java.lang.reflect.Type;
import java.util.Map;
import java.util.UUID;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class Badge extends AbstractQuest {

    BadgeType type;
    double[] requirementValues;
    Stats buff;
    double[] buffValues;

    public Badge(String name, String localizedName,
                 Map<Quest.Requirement, Map<String, Double>> allRequirements,
                 BadgeType type, double[] requirementValues, Stats buff, double[] buffValues) {
        super(name, localizedName, allRequirements);
        this.type = type;
        this.requirementValues = requirementValues;
        this.buff = buff;
        this.buffValues = buffValues;
    }

    public double getCompleted() {
        return allCompleted.values().stream().toList()
                .getFirst().values().stream().toList().getFirst();
    }

    @GlobalSerializer(clazz = Badge.class)
    public static class Serializer implements JsonSerializer<Badge> {

        public JsonElement serialize(Badge badge, Type type,
                                     JsonSerializationContext context) {
            val jsonObject = new JsonObject();

            jsonObject.addProperty("name", badge.getName());
            jsonObject.add("completed",
                    context.serialize(badge.getCompleted(), JsonObject.class));

            return jsonObject;
        }

    }

    @GlobalSerializer(clazz = Badge.class)
    public static class Deserializer implements JsonDeserializer<Badge> {

        public Badge deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
            val jsonObject = new JsonObject();

            val uuid = UUID.fromString(jsonObject.get("id").getAsString());

            return null;
        }
    }

}
