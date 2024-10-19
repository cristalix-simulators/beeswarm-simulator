package dev.matswuuu.beeswarm.launcher.configuration;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.launcher.util.GsonSerializer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Environment extends HashMap<String, List<Map<String, Object>>> {

    public static void registerTypeAdapter() {
        GsonSerializer.configure(gsonBuilder -> gsonBuilder.registerTypeAdapter(Environment.class,
                (JsonDeserializer<Object>) (jsonElement, _, context) -> {
                    var jsonObject = jsonElement.getAsJsonObject();
                    Map<String, Object> globalVariables = context.deserialize(jsonObject.remove("global"),
                            new TypeToken<Map<String, Object>>(){}.getType());

                    var environment = new Environment();

                    for (var e : jsonObject.entrySet()) {
                        var obj = e.getValue().getAsJsonObject();
                        Map<String, Object> variables = context.deserialize(obj,
                                new TypeToken<Map<String, Object>>(){}.getType());
                        variables.putAll(globalVariables);

                        var realms = new ArrayList<Map<String, Object>>();

                        var realmsRange = getRealmsRange(obj.get("REALM_ID"));
                        for (int i = realmsRange[0]; i <= realmsRange[1]; i++) {
                            var v = new HashMap<>(variables);
                            v.put("REALM_ID", i);
                            realms.add(v);
                        }

                        environment.put(e.getKey(), realms);
                    }

                    return environment;
        }));
        GsonSerializer.configure(gsonBuilder -> gsonBuilder.registerTypeAdapter(Duration.class,
                (JsonDeserializer<Duration>) (json, _, _) -> Duration.parse(json.getAsJsonPrimitive().getAsString())
        ));
    }

    /**
     *  Если поля нет или оно - число, то будет создан лишь
     *  1 реалм. Если это JsonObject, то он должен содержать
     *  поля from и to. Будет создано столько реалмов, сколько
     *  равно abs(from - to).
     * @return Диапазон ID реалмов. 0 - from, 1 - to
     */
    private static int[] getRealmsRange(JsonElement realmJson) {
        int from;
        int to;

        switch (realmJson) {
            case null -> {
                from = -1;
                to = -1;
            }
            case JsonPrimitive jsonPrimitive -> {
                if (!jsonPrimitive.isNumber())
                    throw new JsonParseException("REALM_ID must be a number or a json object");

                from = jsonPrimitive.getAsInt();
                to = jsonPrimitive.getAsInt();
            }
            case JsonObject jsonObject -> {
                from = jsonObject.get("from").getAsInt();
                to = jsonObject.get("to").getAsInt();
            }
            default -> throw new JsonParseException("REALM_ID must be a number or a json object");
        }

        if (from > to) throw new RuntimeException("From must be lower than to");

        return new int[]{from, to};
    }

}