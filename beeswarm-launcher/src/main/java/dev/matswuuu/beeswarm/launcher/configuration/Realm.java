package dev.matswuuu.beeswarm.launcher.configuration;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import dev.matswuuu.beeswarm.launcher.util.GsonSerializer;

import java.time.Duration;
import java.util.*;

public record Realm(Collection<SubRealm> subRealms) {

    public static void registerTypeAdapter() {
        GsonSerializer.configure(gsonBuilder -> gsonBuilder.registerTypeAdapter(Realm.class,
                (JsonDeserializer<Object>) (json, _, context) -> {
                    var jsonObject = json.getAsJsonObject();
                    Map<String, Object> variables = context.deserialize(jsonObject,
                            new TypeToken<Map<String, Object>>(){}.getType());

                    var subRealms = new HashSet<SubRealm>();

                    var realmsRange = getRealmsRange(jsonObject.get("REALM_ID"));
                    for (int i = realmsRange[0]; i <= realmsRange[1]; i++) {
                        var subRealmVariables = new HashMap<>(variables);
                        subRealmVariables.put("REALM_ID", i);
                        subRealms.add(new SubRealm(subRealmVariables));
                    }

                    return new Realm(subRealms);
                }));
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
