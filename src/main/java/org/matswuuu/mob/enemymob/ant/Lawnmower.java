package org.matswuuu.mob.enemymob.ant;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import lombok.val;
import org.matswuuu.mob.enemymob.EnemyMob;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

public class Lawnmower extends EnemyMob {

    public Lawnmower(String name,  int damage, double speed, float width, float height) {
        super(name, "", "", 0, damage, 0, speed, width, height, 0, 0, 0, null, false);
    }

    @GsonDeserializer(clazz = Lawnmower.class, files = {"lawnmower"})
    public static class Deserializer implements JsonDeserializer<Lawnmower> {

        @Override
        public Lawnmower deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            val jsonObject = json.getAsJsonObject();

            val name = jsonObject.get("name").getAsString();
            val damage = jsonObject.get("damage").getAsInt();
            val speed = jsonObject.get("speed").getAsDouble();
            val width = jsonObject.get("width").getAsFloat();
            val height = jsonObject.get("height").getAsFloat();

            return new Lawnmower(name, damage, speed, width, height);
        }

    }

}
