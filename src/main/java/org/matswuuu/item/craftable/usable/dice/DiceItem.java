package org.matswuuu.item.craftable.usable.dice;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.checkerframework.checker.units.qual.C;
import org.matswuuu.annotations.GsonDeserializer;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.craftable.usable.UsableItem;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Random;

@Getter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class DiceItem extends UsableItem {
    public static final String CHANNEL = "bss:dice_use";
    double percent;

    public DiceItem(String name, String localizedName, String description, String wordDescription,
                    Map<String, Integer> cost, double percent) {
        super(name, localizedName, description, wordDescription, cost, CHANNEL, 60 * 15);
        this.percent = percent;
    }

    @GsonDeserializer(clazz = DiceItem.class, files = {"diceItem"})
    public static class Deserializer implements JsonDeserializer<DiceItem> {
        @Override
        public DiceItem deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val wordDescription = jsonObject.get("wordDescription").getAsString();

            val percent = jsonObject.get("percent").getAsDouble();
            HashMap<String, Integer> cost = context.deserialize(jsonObject.get("cost"), HashMap.class);

            return new DiceItem(name, localizedName, description, wordDescription, cost, percent);
        }
    }

}
