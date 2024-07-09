package org.matswuuu.item.special.sprout;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.utils.ProbabilityMap;
import org.matswuuu.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class MagicBean extends AbstractItem implements UsableItem {

    ProbabilityMap<String> sprouts;

    public MagicBean(String name, String localizedName, String description, ProbabilityMap<String> sprouts) {
        super(name, localizedName, description);
        this.sprouts = sprouts;
    }

    @GsonSerializer
    public static class Deserializer implements JsonDeserializer<MagicBean> {

        @Override
        public MagicBean deserialize(JsonElement json, Type type,
                                     JsonDeserializationContext context) {
            var jsonObject = json.getAsJsonObject();

            var name = jsonObject.get("name").getAsString();
            var localizedName = jsonObject.get("localizedName").getAsString();
            var description = jsonObject.get("description").getAsString();
            var sproutsBuilder = new ProbabilityMap.Builder<String>();
            for (var e : jsonObject.get("sprouts").getAsJsonObject().entrySet())
                sproutsBuilder.put(e.getValue().getAsInt(), e.getKey());

            return new MagicBean(name, localizedName, description, sproutsBuilder.build());
        }

    }

}
