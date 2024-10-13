package dev.matswuuu.beeswarm.hive.bee.ability.festivegift;

import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.item.AbstractItem;
import dev.matswuuu.beeswarm.item.ItemService;
import dev.matswuuu.beeswarm.user.data.User;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.library.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import ru.cristalix.core.i18n.I18n;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

@Component
@RequiredArgsConstructor(onConstructor_ = @Autowired)
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PlayerCollectFestiveGiftTokenListener {

    GamePlayerService gamePlayerService;
    ItemService itemService;

    @GenericEventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent<FestiveGift> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var player = user.getPlayer();
        var component = giveReward(user, token, "beeswarm.bee.ability.festivegift.gift2");
        player.sendMessage(component);

        var userName = player.getName();
        var onlineUsers = new ArrayList<>(gamePlayerService.getOnlineGamePlayers(User.class));
        Collections.shuffle(onlineUsers);
        for (int i = 0; i < token.getPlayers(); i++) {
            var u = onlineUsers.get(i);
            var c = giveReward(u, token, I18n.of("beeswarm.bee.ability.festivegift.gift", userName));
            u.getPlayer().sendMessage(c);
        }
    }

    private BaseComponent giveReward(User user, FestiveGift festiveGift, String i18n) {
        var userItems = user.getItems();
        var list = new ArrayList<>(festiveGift.getItems().entrySet());
        Collections.shuffle(list);

        var map = new HashMap<AbstractItem, Integer>();
        for (int i = 0; i < list.size() / 2; i++) {
            var entry = list.get(i);
            var itemName = entry.getKey();
            var item = userItems.getOrDefault(itemName, itemService.deserializeItem(itemName));
            var amount = entry.getValue();

            map.put(item, amount);
            item.setAmount(item.getAmount() + amount);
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
