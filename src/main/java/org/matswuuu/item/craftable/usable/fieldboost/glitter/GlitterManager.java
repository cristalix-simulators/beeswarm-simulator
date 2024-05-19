package org.matswuuu.item.craftable.usable.fieldboost.glitter;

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
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;

@GsonDeserializer(clazz = Glitter.class, files = {"glitter"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GlitterManager implements Manager, JsonDeserializer<Glitter> {

    UserRepository userRepository;
    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onPlayerActivateUsableItem(UserActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Glitter glitter)) return;

        val user = event.getUser();

        val field = fieldManager.getField(user);
        if (field == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            return;
        }

        fieldEffectManager.execute(user, field, glitter);
        userRepository.changeItemAmount(user, glitter, -1);
    }

    @Override
    public Glitter deserialize(JsonElement json, Type type,
                               JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val duration = jsonObject.get("duration").getAsDouble();
        val percent = jsonObject.get("percent").getAsDouble();
        val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

        return new Glitter(name, localizedName, description, cost, duration, percent);
    }

}
