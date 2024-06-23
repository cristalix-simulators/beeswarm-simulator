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
import org.bukkit.event.Listener;
import org.matswuuu.field.Field;
import org.matswuuu.injection.Manager;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class GlitterManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    FieldEffectService fieldEffectService;

    @EventHandler
    public void onPlayerActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Glitter glitter)) return;

        val user = event.getUser();

        val field = fieldService.getField(user);
        if (field == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            return;
        }

        if (field.getFieldColor() == Field.FieldColor.INFINITY) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification1");
            return;
        }

        fieldEffectService.execute(user, List.of(field), glitter);
        userRepository.changeItemAmount(user, glitter, -1);
    }

}
