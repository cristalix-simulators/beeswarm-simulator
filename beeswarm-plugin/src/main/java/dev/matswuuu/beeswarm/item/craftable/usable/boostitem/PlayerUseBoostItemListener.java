package dev.matswuuu.beeswarm.item.craftable.usable.boostitem;

import dev.matswuuu.beeswarm.effect.EffectManager;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectEndEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.utils.MessageUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import jakarta.annotation.PostConstruct;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class PlayerUseBoostItemListener implements Listener {

    List<BoostItem> boostItems = new ArrayList<>();
    EffectManager effectManager;

    @Autowired
    public void getBoostItems(ItemService itemService) {
        boostItems.addAll(itemService.getItems(BoostItem.class));
    }

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<BoostItem> event) {
        var user = event.getGamePlayer();
        var item = event.getItem();
        var userEffects = user.getEffects();

        var stop = item.getStop();
        if (stop != null) {
            for (var i : stop) {
                var container = userEffects.get(i);
                if (container != null) new UserEffectEndEvent<>(user, container).callEvent();
            }
        }

        var itemName = item.getName();
        for (var i : boostItems) {
            var s = i.getStop();
            if (s != null && s.contains(itemName) && userEffects.containsKey(i.getName())) {
                MessageUtil.sendMessage(user, "beeswarm.boostitem.parallelusage");
                event.setAmount(0);
                return;
            }
        }

        if (userEffects.containsKey(itemName))
            new UserEffectEndEvent<>(user, userEffects.get(itemName)).callEvent();

        new UserEffectStartEvent(user, item).callEvent();
    }

}