package org.matswuuu.item.special.buffitem;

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
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BuffItemManager implements Manager, JsonDeserializer<BuffItem> {

    UserRepository userRepository;
    BoostItemService boostItemService;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BuffItem buffItem)) return;

        var user = event.getUser();

        boostItemService.execute(user, buffItem);
        userRepository.changeItemAmount(user, buffItem, -1);
    }

    @Override
    public BuffItem deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var duration = jsonObject.get("duration").getAsDouble();
        var buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

        var args = buffs.values().stream().map(v -> STR."\{v * 100}%").toList();
        var description = I18n.of(jsonObject.get("description").getAsString(), args);

        return new BuffItem(name, localizedName, description, buffs, duration);
    }

}
