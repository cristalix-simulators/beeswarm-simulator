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
import org.bukkit.event.Listener;
import org.matswuuu.injection.Manager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public final class BuffItemManager implements Listener {

    UserRepository userRepository;
    BoostItemService boostItemService;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof BuffItem buffItem)) return;

        var user = event.getUser();

        boostItemService.execute(user, buffItem);
        userRepository.changeItemAmount(user, buffItem, -1);
    }

}
