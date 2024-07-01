package org.matswuuu.item.special.jellybeans;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.matswuuu.injection.GsonManager;
import org.matswuuu.injection.InitializableManager;
import org.matswuuu.event.item.UserActivateUsableItemEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldService;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemService;
import org.matswuuu.token.TokenManager;
import org.matswuuu.user.data.Stats;
import org.matswuuu.user.data.User;
import org.matswuuu.user.UserRepository;

import java.lang.reflect.Type;
import java.util.*;

@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @__(@Inject))
public final class JellyBeansManager implements InitializableManager, JsonDeserializer<JellyBeans> {

    GsonManager gsonManager;
    UserRepository userRepository;
    FieldService fieldService;
    TokenManager tokenManager;
    BoostItemService boostItemService;

    @NonFinal
    Bean sharingBonusBean;

    @Override
    public void initialize() {
        val sharingBonusBeanBuffs = new EnumMap<Stats, Double>(Stats.class){{
            put(Stats.CONVERT_RATE, 1.0);
            put(Stats.WHITE_POLLEN, 0.1);
            put(Stats.RED_POLLEN, 0.1);
            put(Stats.BLUE_POLLEN, 0.1);
        }};

        sharingBonusBean = new Bean("sharing_bonus_bean", sharingBonusBeanBuffs);
    }

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof JellyBeans jellyBeans)) return;

        val user = event.getUser();
        if (fieldService.isOnField(user)) return;

        val field = fieldService.getField(user);

        val amount = jellyBeans.getAmount();
        val beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var bean = gsonManager.getGson(beans.get(i), Bean.class);
            bean.setOwnerUuid(user.getId());
            val loc = field.getRandomFlowerBlock().getBlock().getLocation();
            bean.create(loc);

            tokenManager.add(bean, null, loc);
        }

        userRepository.changeItemAmount(user, jellyBeans, -1);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bean bean)) return;

        val user = event.getUser();
        val player = user.getPlayer();

        val ownerPlayer = Bukkit.getPlayer(bean.getOwnerUuid());
        if (ownerPlayer.isOnline() && !player.equals(ownerPlayer)) {
            User ownerUser = ownerPlayer.getBungeePlayer();
            boostItemService.execute(ownerUser, sharingBonusBean);
        }

        boostItemService.execute(user, bean);
    }

    @Override
    public JellyBeans deserialize(JsonElement json, Type type,
                                  JsonDeserializationContext context) {
        val jsonObject = json.getAsJsonObject();

        val name = jsonObject.get("name").getAsString();
        val localizedName = jsonObject.get("localizedName").getAsString();
        val description = jsonObject.get("description").getAsString();
        val amount = jsonObject.get("amount").getAsInt();
        val beans = new HashSet<JsonElement>();
        for (val j : jsonObject.get("beans").getAsJsonArray())
            beans.add(j);

        return new JellyBeans(name, localizedName, description, amount, beans);
    }

}
