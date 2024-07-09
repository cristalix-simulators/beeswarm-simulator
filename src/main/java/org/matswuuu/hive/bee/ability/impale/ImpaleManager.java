package org.matswuuu.hive.bee.ability.impale;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import dev.matswuuu.util.AdvancedModTransfer;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.injection.Manager;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class ImpaleManager implements Manager, JsonDeserializer<Impale> {

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Impale)) return;

        var user = event.getUser();
        var targets = user.getTargetMobs();
        for (var target : targets) {
            var health = (int) (target.getHealth() * 0.95);
            target.setHealth(Math.min(health, 7_500));
        }

        new AdvancedModTransfer().send("bss:impale", user);
    }

    @Override
    public Impale deserialize(JsonElement json, Type type,
                              JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = I18n.of(jsonObject.get("description").getAsString(), "5%");

        return new Impale(name, localizedName, description);
    }

}
