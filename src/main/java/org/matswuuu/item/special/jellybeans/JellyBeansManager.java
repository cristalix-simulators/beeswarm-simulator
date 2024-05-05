package org.matswuuu.item.special.jellybeans;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.matswuuu.event.item.UserActivatesUsableItemEvent;
import org.matswuuu.event.token.UserCollectTokenEvent;
import org.matswuuu.field.FieldManager;
import org.matswuuu.item.craftable.usable.boostitem.BoostItemManager;
import org.matswuuu.token.TokenManager;
import org.matswuuu.user.Stats;
import org.matswuuu.user.User;
import org.matswuuu.utils.GsonUtility;
import org.matswuuu.utils.annotations.Manager;

import java.util.*;

@Manager
@Singleton
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public final class JellyBeansManager implements Listener {

    FieldManager fieldManager;
    TokenManager tokenManager;
    BoostItemManager boostItemManager;
    Bean sharingBonusBean;

    @Inject
    public JellyBeansManager(FieldManager fieldManager, TokenManager tokenManager, BoostItemManager boostItemManager) {
        this.fieldManager = fieldManager;
        this.tokenManager = tokenManager;
        this.boostItemManager = boostItemManager;

        val sharingBonusBeanName = "sharing_bonus";
        val sharingBonusBeanBuffs = new EnumMap<Stats, Double>(Stats.class){{
            put(Stats.CONVERT_RATE, 1.0);
            put(Stats.WHITE_POLLEN, 0.1);
            put(Stats.RED_POLLEN, 0.1);
            put(Stats.BLUE_POLLEN, 0.1);
        }};

        sharingBonusBean = new Bean(sharingBonusBeanName, sharingBonusBeanBuffs);
    }

    @EventHandler
    public void onUserActivatesUsableItem(UserActivatesUsableItemEvent event) {
        if (!(event.getItem() instanceof JellyBeans jellyBeans)) return;

        val user = event.getUser();
        if (fieldManager.isUserOnField(user)) return;

        val field = fieldManager.getField(user);

        val amount = jellyBeans.getAmount();
        val beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            Bean bean = GsonUtility.getGson(beans.get(i), "bean");
            bean.setOwnerUuid(user.getUuid());
            val loc = field.getRandomFlowerBlock().getBlock().getLocation();
            bean.create(loc);

            tokenManager.add(bean);
        }

        user.changeItemAmount(jellyBeans, -1);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof Bean bean)) return;

        val user = event.getUser();
        val player = user.getPlayer();

        val ownerPlayer = Bukkit.getPlayer(bean.getOwnerUuid());
        if (ownerPlayer.isOnline() && !player.equals(ownerPlayer)) {
            User ownerUser = ownerPlayer.getBungeePlayer();
            boostItemManager.execute(ownerUser, sharingBonusBean);
        }

        boostItemManager.execute(user, bean);
    }

}
