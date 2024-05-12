package org.matswuuu.hive.bee.abilities.boost;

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
import org.matswuuu.hive.bee.abilities.AbstractAbility;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = BoostAbility.class, files = {"boost"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class BoostManager implements Manager, JsonDeserializer<BoostAbility> {

    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BoostAbility boostAbility)) return;

        val user = event.getUser();
        boostItemManager.execute(user, boostAbility);
    }

    public BoostAbility deserialize(JsonElement json, Type type,
                                    JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val abilityType = AbstractAbility.AbilityType.valueOf(
                jsonObject.get("type").getAsString());
        val duration = jsonObject.get("duration").getAsDouble();
        val max = jsonObject.get("max").getAsInt();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

        return new BoostAbility(name, localizedName, abilityType, duration, max, buffs);
    }

}
