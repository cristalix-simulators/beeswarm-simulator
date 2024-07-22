package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.BoostItemManager;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class JellyBeansManager implements Listener {

    UserDataService userDataService;
    UserRepository userRepository;
    FieldService fieldService;
    TokenService tokenService;
    BoostItemManager boostItemManager;

    @NonFinal
    Bean bonusBean;

    @EventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent event) {
        if (!(event.getItem() instanceof JellyBeans jellyBeans)) return;

        if (bonusBean == null) bonusBean = jellyBeans.getSharingBonusBean();

        var user = event.getGamePlayer();
        if (fieldService.isOnField(user)) return;

        var field = fieldService.getField(user);

        var amount = jellyBeans.getAmount();
        var beans = new ArrayList<>(jellyBeans.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var beanEffect = new BeanEffect(beans.get(i), user.getId());
            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            beanEffect.create(loc);

            tokenService.add(beanEffect, null, loc);
        }

        userRepository.changeItemAmount(user, jellyBeans, -1);
    }

    @EventHandler
    public void onUserCollectsToken(UserCollectTokenEvent event) {
        if (!(event.getToken() instanceof BeanEffect beanEffect)) return;

        var user = event.getGamePlayer();
        var player = user.getPlayer();

        var ownerUuid = beanEffect.getOwnerUuid();
        var ownerPlayer = Bukkit.getPlayer(ownerUuid);
        if (ownerPlayer.isOnline() && !ownerPlayer.equals(player)) {
            var ownerUser = userDataService.getUser(ownerUuid);
            boostItemManager.execute(ownerUser, new BeanEffect(bonusBean, null));
        }

        boostItemManager.execute(user, beanEffect);
    }

}
