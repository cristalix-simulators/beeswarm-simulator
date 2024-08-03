package dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.glitter;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.field.Field;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.craftable.usable.fieldboost.FieldEffectManager;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseGlitterListener implements Listener {

    FieldService fieldService;
    FieldEffectManager fieldEffectManager;

    @GenericEventHandler
    public void onPlayerActivateUsableItem(UserActivateUsableItemEvent<Glitter> event) {
        var user = event.getGamePlayer();

        var field = fieldService.verifyOnField(user);
        if (field == null) {
            event.setAmount(0);
            return;
        }

        if (field.getFieldColor() == Field.FieldColor.INFINITY) {
            MessageUtil.sendMessage(user, "beeswarm.field.notification1");
            event.setAmount(0);
            return;
        }

        fieldEffectManager.execute(user, List.of(field), event.getItem());
    }

}
