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
import org.matswuuu.token.TokenService;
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
    TokenService tokenService;
    BoostItemService boostItemService;

    @NonFinal
    Bean sharingBonusBean;

    @Override
    public void initialize() {
        var sharingBonusBeanBuffs = new EnumMap<Stats, Double>(Stats.class){{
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

        var user = event.getUser();
        if (fieldService.isOnField(user)) return;

        var field = fieldService.getField(user);

        var amount = jellyBeans.getAmount();
        var beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var bean = gsonManager.getGson(beans.get(i), Bean.class);
            bean.setOwnerUuid(user.getId());
            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            bean.create(loc);

            tokenService.add(bean, null, loc);
        }

        userRepository.changeItemAmount(user, jellyBeans, -1);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bean bean)) return;

        var user = event.getUser();
        var player = user.getPlayer();

        var ownerPlayer = Bukkit.getPlayer(bean.getOwnerUuid());
        if (ownerPlayer.isOnline() && !player.equals(ownerPlayer)) {
            User ownerUser = ownerPlayer.getBungeePlayer();
            boostItemService.execute(ownerUser, sharingBonusBean);
        }

        boostItemService.execute(user, bean);
    }

    @Override
    public JellyBeans deserialize(JsonElement json, Type type,
                                  JsonDeserializationContext context) {
        var jsonObject = json.getAsJsonObject();

        var name = jsonObject.get("name").getAsString();
        var localizedName = jsonObject.get("localizedName").getAsString();
        var description = jsonObject.get("description").getAsString();
        var amount = jsonObject.get("amount").getAsInt();
        var beans = new HashSet<JsonElement>();
        for (var j : jsonObject.get("beans").getAsJsonArray())
            beans.add(j);

        return new JellyBeans(name, localizedName, description, amount, beans);
    }

}
