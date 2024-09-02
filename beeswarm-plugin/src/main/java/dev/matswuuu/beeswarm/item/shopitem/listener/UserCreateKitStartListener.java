package dev.matswuuu.beeswarm.item.shopitem.listener;

import dev.matswuuu.beeswarm.item.shopitem.AbstractShopItem;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.event.gameplayer.GamePlayerCreateEvent;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.Map;

@ConfigurationProperties("kit.start")
@Component
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class UserCreateKitStartListener {

    UserRepository userRepository;

    @NonFinal
    Map<String, Integer> items;

    @GenericEventHandler
    public void onGamePlayerCreate(GamePlayerCreateEvent<User> event) {
        var user = event.getGamePlayer();
        var equipment = user.getEquipment();
        var limitedItemsPurchased = user.getLimitedItemsPurchased();
        for (var e : items.entrySet()) {
            var amount = e.getValue();
            var item = userRepository.changeItemAmount(user, e.getKey(), amount);

            if (item instanceof AbstractShopItem shopItem) {
                equipment.put(shopItem.getPart(), shopItem);
                limitedItemsPurchased.put(item.getName(), amount);
            }
        }
    }

}
