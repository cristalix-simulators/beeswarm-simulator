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
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeManager;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.GsonDeserializer;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.ArrayList;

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
        if (!(event.getItem() instanceof DiceItem diceItem)) return;

        val user = event.getUser();
        val amount = beeManager.countBees(user);
        val fields = new ArrayList<Field>();
        for (int i = 0; i < diceItem.getFieldAmount(); i++) {
            fields.add(fieldManager.getRandomField(amount, fields.toArray(Field[]::new)));
        }

        fieldEffectManager.execute(user, fields, diceItem);
        userRepository.changeItemAmount(user, diceItem, -1);
    }

    @Override
    public DiceItem deserialize(JsonElement json, Type type,
                                JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val duration = jsonObject.get("duration").getAsDouble();
        val percent = jsonObject.get("percent").getAsDouble();
        val cost = GsonUtility.getItemMap(jsonObject.get("cost"));
        val fieldAmount = jsonObject.get("fieldAmount").getAsInt();
        val description = I18n.of(jsonObject.get("description").getAsString(),
                STR."\{(int) (percent * 100)}%");

        return new DiceItem(name, localizedName, description, cost, duration,
                percent, fieldAmount);
    }

}