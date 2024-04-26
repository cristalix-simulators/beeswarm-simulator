package org.matswuuu.item.special.buffitem;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.matswuuu.effect.Effect;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Map;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class BuffItem extends AbstractItem implements UsableItem, Effect {

    String effectName;
    Map<Stats, Double> buffs;
    double duration;
    int max = 1;

    public BuffItem(String name, String localizedName, String description, String wordDescription, Map<Stats, Double> buffs, double duration) {
        super(name, localizedName, description, wordDescription);
        this.effectName = name;
        this.buffs = buffs;
        this.duration = duration;
    }

    @GsonDeserializer(clazz = BuffItem.class, files = {"buffItem"})
    public static class Deserializer implements JsonDeserializer<BuffItem> {

        @Override
        public BuffItem deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val duration = jsonObject.get("duration").getAsDouble();
            val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

            return new BuffItem(name, localizedName, description, wordDescription, buffs, duration);
        }

    }

}
