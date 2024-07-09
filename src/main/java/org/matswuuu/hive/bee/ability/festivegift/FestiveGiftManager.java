package org.matswuuu.hive.bee.ability.festivegift;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.val;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TranslatableComponent;
import org.bukkit.event.EventHandler;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.injection.Manager;
import org.matswuuu.item.AbstractItem;
import org.matswuuu.item.ItemService;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.user.mongo.UserDataService;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.*;

@RequiredArgsConstructor(onConstructor = @__(@Inject))
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGiftManager implements Manager, JsonDeserializer<FestiveGift> {

    UserRepository userRepository;
    UserDataService userDataService;
    ItemService itemService;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof FestiveGift festiveGift)) return;

        var user = event.getUser();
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

    @Override
    public FestiveGift deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();
        var players = jsonObject.get("players").getAsInt();
        var items = GsonUtility.getItemMap(jsonObject.get("items"));

        return new FestiveGift(name, localizedName, description, players, items);
    }

}
