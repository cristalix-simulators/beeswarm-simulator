package org.matswuuu.mob.enemymob.ant;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public class Ant extends EnemyMob {

    public Ant(String name, String localizedName, String description, int maxHealth, int damage, int despawnRadius,
               double speed, float width, float height) {
        super(name, localizedName, description, maxHealth, damage, despawnRadius, speed, width, height);
    }

    @GsonDeserializer(clazz = Ant.class, files = {"ant"})
    public static class Deserializer implements JsonDeserializer<Ant> {

        @Override
        public Ant deserialize(JsonElement json, Type type,
                                         JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val localizedName = jsonObject.get("localizedName").getAsString();
            val description = jsonObject.get("description").getAsString();
            val maxHealth = jsonObject.get("health").getAsInt();
            val damage = jsonObject.get("damage").getAsInt();
            val despawnRadius = jsonObject.get("despawnRadius").getAsInt();
            val speed = jsonObject.get("speed").getAsDouble();
            val width = jsonObject.get("width").getAsFloat();
            val height = jsonObject.get("height").getAsFloat();

            return new Ant(name, localizedName, description, maxHealth, damage, despawnRadius,
                    speed, width, height);
        }

    }

}
