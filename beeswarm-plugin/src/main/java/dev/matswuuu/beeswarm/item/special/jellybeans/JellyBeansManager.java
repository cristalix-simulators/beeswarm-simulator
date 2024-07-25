package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.item.craftable.usable.boostitem.PlayerUseBoostItemListener;
import dev.matswuuu.beeswarm.token.TokenService;
import dev.matswuuu.beeswarm.user.UserRepository;
import dev.matswuuu.beeswarm.user.mongo.UserDataService;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.Effect;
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
    FieldService fieldService;
    TokenService tokenService;

    @NonFinal
    Bean bonusBean;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<JellyBeans> event) {
        var item = event.getItem();
        if (bonusBean == null) bonusBean = item.getSharingBonusBean();

        var user = event.getGamePlayer();
        if (fieldService.verifyOnField(user) == null) return;

        var field = fieldService.getField(user);

        var amount = item.getAmount();
        var beans = new ArrayList<>(item.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var beanEffect = new BeanEffect(beans.get(i), user.getId());
            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            beanEffect.create(loc);

            tokenService.add(beanEffect, null, loc);
        }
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
            new UserEffectStartEvent(ownerUser, new BeanEffect(bonusBean, null)).callEvent();
        }

        new UserEffectStartEvent(user, beanEffect).callEvent();
    }

}
