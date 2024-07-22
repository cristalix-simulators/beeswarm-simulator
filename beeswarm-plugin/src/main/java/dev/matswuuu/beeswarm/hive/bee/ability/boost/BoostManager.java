package dev.matswuuu.beeswarm.hive.bee.ability.boost;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItemManager;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class BoostManager implements Listener {

    BoostItemManager boostItemManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BoostAbility boostAbility)) return;

        var user = event.getGamePlayer();
        boostItemManager.execute(user, boostAbility);
    }

//    public BoostAbility deserialize(JsonElement json, Type type,
//                                    JsonDeserializationContext context) {
//        var jsonObject = json.getAsJsonObject();
//
//        var name = jsonObject.get("name").getAsString();
//        var localizedName = jsonObject.get("localizedName").getAsString();
//        var abilityType = AbstractAbility.AbilityType.valueOf(
//                jsonObject.get("type").getAsString());
//        var duration = jsonObject.get("duration").getAsDouble();
//        var max = jsonObject.get("max").getAsInt();
//        var buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));
//
//        var value = buffs.values().stream()
//                .map(v -> STR."\{(int) (v * 100)}%")
//                .findFirst()
//                .orElse(null);
//        var description = I18n.of(jsonObject.get("description").getAsString(),
//                max, value, (int) duration);
//
//        return new BoostAbility(name, localizedName, description, abilityType,
//                duration, max, buffs);
//    }

}
