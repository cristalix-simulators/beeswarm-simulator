package org.matswuuu.item.craftable.usable.fieldboost.dice;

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
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;

import java.lang.reflect.Type;
import java.util.Random;

@GsonDeserializer(clazz = DiceItem.class, files = {"diceItem"})
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public final class DiceItemManager implements Manager, JsonDeserializer<DiceItem> {

    UserRepository userRepository;
    FieldManager fieldManager;
    BeeManager beeManager;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof DiceItem diceItem)) return;

        val user = event.getUser();
        val amount = beeManager.countBees(user);
        val random = new Random();
        val fields = fieldManager.getFields().values().stream()
                .filter(f -> f.getBeesRequired() <= amount)
                .toList();

        val field = fields.get(random.nextInt(fields.size()));

        fieldEffectManager.execute(user, field, diceItem);
        userRepository.changeItemAmount(user, diceItem, -1);
    }

    @Override
    public DiceItem deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val duration = jsonObject.get("duration").getAsDouble();
        val percent = jsonObject.get("percent").getAsDouble();
        val cost = GsonUtility.getItemMap(jsonObject.get("cost"));

        return new DiceItem(name, localizedName, description, cost, duration, percent);
    }

}