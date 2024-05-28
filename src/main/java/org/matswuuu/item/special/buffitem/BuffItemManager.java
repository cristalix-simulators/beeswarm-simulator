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
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = BuffItem.class, files = {"buffItem"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class BuffItemManager implements Manager, JsonDeserializer<BuffItem> {

    UserRepository userRepository;
    BoostItemManager boostItemManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BuffItem buffItem)) return;

        val user = event.getUser();

        boostItemManager.execute(user, buffItem);
        userRepository.changeItemAmount(user, buffItem, -1);
    }

    @Override
    public BuffItem deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val duration = jsonObject.get("duration").getAsDouble();
        val buffs = GsonUtility.getBuffsMap(jsonObject.get("buffs"));

        val args = buffs.values().stream().map(v -> STR."\{v * 100}%").toList();
        val description = I18n.of(jsonObject.get("description").getAsString(), args);

        return new BuffItem(name, localizedName, description, buffs, duration);
    }

}
