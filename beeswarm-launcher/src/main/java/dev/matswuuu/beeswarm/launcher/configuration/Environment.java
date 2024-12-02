package dev.matswuuu.beeswarm.launcher.configuration;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.launcher.util.GsonSerializer;

import java.time.Duration;
import java.util.*;

public class Environment extends ArrayList<Realm> {

    public static void registerTypeAdapter() {
        GsonSerializer.configure(gsonBuilder -> gsonBuilder.registerTypeAdapter(Environment.class,
                (JsonDeserializer<Environment>) (json, _, context) -> {
                    var jsonObject = json.getAsJsonObject();
                    Map<String, Object> globalVariables = context.deserialize(jsonObject.remove("global"),
                            new TypeToken<Map<String, Object>>(){}.getType());

                    var environment = new Environment();
                    for (var value : jsonObject.asMap().values()) {
                        Realm realm = context.deserialize(value, Realm.class);
                        for (var subRealm : realm.subRealms())
                            subRealm.variables().putAll(globalVariables);
                        environment.add(realm);
                    }

                    return environment;
                }
        ));
        GsonSerializer.configure(gsonBuilder -> gsonBuilder.registerTypeAdapter(Duration.class,
                (JsonDeserializer<Duration>) (json, _, _) ->
                        Duration.parse(json.getAsJsonPrimitive().getAsString())
        ));
    }

}