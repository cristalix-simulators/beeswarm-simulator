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
import org.matswuuu.item.ItemManager;
import org.matswuuu.user.User;
import org.matswuuu.user.UserRepository;
import org.matswuuu.utils.GsonUtility;
import ru.cristalix.core.i18n.I18n;

import java.lang.reflect.Type;
import java.util.*;

@RequiredArgsConstructor(onConstructor = @__(@Inject))
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class FestiveGiftManager implements Manager, JsonDeserializer<FestiveGift> {

    UserRepository userRepository;
    ItemManager itemManager;

    @EventHandler
    public void onPlayerCollectToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof FestiveGift festiveGift)) return;

        val user = event.getUser();
        val userName = user.getPlayer().getName();
        val onlineUsers = userRepository.getOnlineUsers();
        Collections.shuffle(onlineUsers);
        for (int i = 0; i < festiveGift.getPlayers(); i++) {
            val u = onlineUsers.get(i);
            val reward = new HashMap<String, Integer>();

            for (int j = 0; j < festiveGift.getItems().size() / 2; j++) {
                val entry = giveReward(festiveGift);
                reward.merge(entry.getKey(), entry.getValue(), Integer::sum);
                userRepository.changeItemAmount(u, entry.getKey(), entry.getValue());
            }

            val components = new ArrayList<BaseComponent>();
            for (val e : reward.entrySet()) {
                val item = itemManager.getItem(e.getKey());
                val amount = e.getValue();
                components.add(new TranslatableComponent(
                        I18n.of(item.getLocalizedName(), I18n.of("beeswarm.util.amount", amount))));
            }

            val component = new TranslatableComponent(I18n.of("beeswarm.bee.ability.festivegift.gift", userName));
            component.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    components.toArray(BaseComponent[]::new)));
        }
    }

    private Map.Entry<String, Integer> giveReward(User user, FestiveGift festiveGift) {
        val random = new Random();
        val list = festiveGift.getItems().entrySet().stream().toList();

        return list.get(random.nextInt(list.size()));
    }

    @Override
    public FestiveGift deserialize(JsonElement json, Type type,
                                   JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val players = jsonObject.get("players").getAsInt();
        val items = GsonUtility.getItemMap(jsonObject.get("items"));

        return new FestiveGift(name, localizedName, description, players, items);
    }

}
