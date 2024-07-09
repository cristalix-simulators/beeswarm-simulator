package org.matswuuu.hive.bee.ability.boost;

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
import org.matswuuu.hive.bee.ability.AbstractAbility;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoostManager implements Manager, JsonDeserializer<BoostAbility> {

    BoostItemService boostItemService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BoostAbility boostAbility)) return;

        var user = event.getUser();
        boostItemService.execute(user, boostAbility);
    }

    public BoostAbility deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var abilityType = AbstractAbility.AbilityType.valueOf(
                jsonObject.get("type").getAsString());
        var duration = jsonObject.get("duration").getAsDouble();
        var max = jsonObject.get("max").getAsInt();
        var buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

        var value = buffs.values().stream()
                .map(v -> STR."\{(int) (v * 100)}%")
                .findFirst()
                .orElse(null);
        var description = I18n.of(jsonObject.get("description").getAsString(),
                max, value, (int) duration);

        return new BoostAbility(name, localizedName, description, abilityType,
                duration, max, buffs);
    }

}
