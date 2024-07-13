package org.matswuuu.item.craftable.usable.fieldboost.glitter;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.field.Field;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.MessageUtil;
import org.matswuuu.event.user.item.usable.UserActivateUsableItemEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class GlitterManager implements Listener {

    UserRepository userRepository;
    FieldService fieldService;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onPlayerActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof Glitter glitter)) return;

        var user = event.getGamePlayer();

        var field = fieldService.getField(user);
        if (field == null) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification");
            return;
        }

        if (field.getFieldColor() == Field.FieldColor.INFINITY) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification1");
            return;
        }

        fieldEffectManager.execute(user, List.of(field), glitter);
        userRepository.changeItemAmount(user, glitter, -1);
    }

}
