package org.matswuuu.item.craftable.usable.fieldboost.glitter;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.AbstractManager;
import org.matswuuu.utils.Utils;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.fieldboost.FieldEffectManager;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor = @__(@Inject))
public class GlitterManager implements AbstractManager {

    FieldManager fieldManager;
    FieldEffectManager fieldEffectManager;

    @EventHandler
    public void onPlayerActivateUsableItem(UserActivatesUsableItemEvent event) {
        val item = event.getItem();
        if (!(item instanceof Glitter glitter)) return;

        val user = event.getUser();

        val field = fieldManager.getField(user);
        if (field == null) {
            Utils.sendMessage(user, "beeswarm.field.notification");
            return;
        }

        fieldEffectManager.execute(user, field, glitter);
        user.changeItemAmount(glitter, -1);
    }

}
