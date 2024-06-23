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
import org.bukkit.event.Listener;
import org.matswuuu.field.Field;
import org.matswuuu.hive.bee.BeeService;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.ArrayList;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class DiceItemService implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    BeeService beeService;
    FieldEffectService fieldEffectService;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof DiceItem diceItem)) return;

        val user = event.getUser();
        val amount = beeService.countBees(user);
        val fields = new ArrayList<Field>();
        for (int i = 0; i < diceItem.getFieldAmount(); i++) {
            fields.add(fieldService.getRandomField(amount, fields.toArray(Field[]::new)));
        }

        fieldEffectService.execute(user, fields, diceItem);
        userRepository.changeItemAmount(user, diceItem, -1);
    }

}