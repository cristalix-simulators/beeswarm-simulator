package org.matswuuu.hive.bee.ability.festivegift;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.user.token.UserCollectTokenEvent;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.util.*;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGiftManager implements Listener {

    UserRepository userRepository;
    UserDataService userDataService;
    ItemService itemService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof FestiveGift festiveGift)) return;

        var user = event.getGamePlayer();
        var player = user.getPlayer();
        var component = giveReward(user, festiveGift, "beeswarm.bee.ability.festivegift.gift2");
        player.sendMessage(component);

        var userName = player.getName();
        var onlineUsers = new ArrayList<>(userDataService.getOnlineUsers());
        Collections.shuffle(onlineUsers);
        for (int i = 0; i < festiveGift.getPlayers(); i++) {
            var u = onlineUsers.get(i);
            var c = giveReward(u, festiveGift, I18n.of("beeswarm.bee.ability.festivegift.gift", userName));
            u.getPlayer().sendMessage(c);
        }
    }

    private BaseComponent giveReward(User user, FestiveGift festiveGift, String i18n) {
        var list = new ArrayList<>(festiveGift.getItems().entrySet());
        Collections.shuffle(list);

        var map = new HashMap<AbstractItem, Integer>();
        for (int i = 0; i < list.size() / 2; i++) {
            var entry = list.get(i);
            var item = itemService.getItem(entry.getKey());
            var amount = entry.getValue();

            map.put(item, amount);
            userRepository.changeItemAmount(user, item, amount);
        }

        var components = new ArrayList<BaseComponent>();
        for (var e : map.entrySet()) {
            var item = e.getKey();
            var amount = e.getValue();

            components.add(new TranslatableComponent(
                    I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));
        }

        var component = new TranslatableComponent(i18n);
        component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                components.toArray(BaseComponent[]::new)));

        return component;
    }

}
