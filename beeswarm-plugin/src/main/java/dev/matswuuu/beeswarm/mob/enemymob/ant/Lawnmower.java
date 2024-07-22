package dev.matswuuu.beeswarm.mob.enemymob.ant;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import dev.matswuuu.beeswarm.mob.enemymob.EnemyMob;
import dev.matswuuu.beeswarm.utils.annotations.GsonSerializer;

import java.lang.reflect.Type;

public class Lawnmower extends EnemyMob {

    public Lawnmower(String name,  int damage, double speed, float width, float height) {
        super(name, "", "", 0, damage, speed, width, height, 0, 0, 0, null, false, 1);
    }

    @GsonSerializer
    public static class Deserializer implements JsonDeserializer<Lawnmower> {

        @Override
        public Lawnmower deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
            var jsonObject = json.getAsJsonObject();

            var name = jsonObject.get("name").getAsString();
            var damage = jsonObject.get("damage").getAsInt();
            var speed = jsonObject.get("speed").getAsDouble();
            var width = jsonObject.get("width").getAsFloat();
            var height = jsonObject.get("height").getAsFloat();

            return new Lawnmower(name, damage, speed, width, height);
        }

    }

}
