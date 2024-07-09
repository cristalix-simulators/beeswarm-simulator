package org.matswuuu.hive.bee.ability.goo;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.special.goo.GooManager;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GumdropBarrageManager implements Manager, JsonDeserializer<GumdropBarrage> {

    GooManager gooManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof GumdropBarrage)) return;

        var user = event.getUser();
        gooManager.gumdrop(user, 13, 13);
    }

    @Override
    public GumdropBarrage deserialize(JsonElement json, Type type,
                                      JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();

        return new GumdropBarrage(name, localizedName, description);
    }

}