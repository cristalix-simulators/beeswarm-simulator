package dev.matswuuu.beeswarm.item.special.jellybeans;

import dev.matswuuu.beeswarm.event.token.TokenSpawnEvent;
import dev.matswuuu.beeswarm.event.user.item.usable.UserActivateUsableItemEvent;
import dev.matswuuu.beeswarm.event.user.stats.effect.UserEffectStartEvent;
import dev.matswuuu.beeswarm.event.user.token.UserCollectTokenEvent;
import dev.matswuuu.beeswarm.event.user.token.UserTokenSpawnEvent;
import dev.matswuuu.beeswarm.field.FieldService;
import dev.matswuuu.beeswarm.utils.UserUtil;
import dev.matswuuu.sprukkit.library.listener.event.annotations.GenericEventHandler;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import org.bukkit.Bukkit;
import org.bukkit.event.Listener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = @Autowired)
public class JellyBeansManager {

    FieldService fieldService;

    @NonFinal
    Bean bonusBean;

    @GenericEventHandler
    public void onUserActivateUsableItem(UserActivateUsableItemEvent<JellyBeans> event) {
        var item = event.getItem();
        if (bonusBean == null) bonusBean = item.getSharingBonusBean();

        var user = event.getGamePlayer();
        if (fieldService.verifyOnField(user) == null) {
            event.setAmount(0);
            return;
        }

        var field = fieldService.getField(user);

        var amount = item.getBeansAmount();
        var beans = new ArrayList<>(item.getBeans());
        Collections.shuffle(beans);

        for (int i = 0; i < amount; i++) {
            var beanEffect = new BeanEffect(beans.get(i), user.getId());
            var loc = field.getRandomFlowerBlock().getBlock().getLocation();
            beanEffect.createEntity(loc);
            beanEffect.spawnEntity(loc);
            new UserTokenSpawnEvent<>(user, beanEffect).callEvent();
        }
    }

    @GenericEventHandler
    public void onUserCollectsToken(UserCollectTokenEvent<BeanEffect> event) {
        var user = event.getGamePlayer();
        var token = event.getToken();
        var player = user.getPlayer();

        var ownerUuid = token.getOwnerUuid();
        var ownerPlayer = Bukkit.getPlayer(ownerUuid);
        if (ownerPlayer.isOnline() && !ownerPlayer.equals(player)) {
            var ownerUser = UserUtil.getUser(ownerUuid);
            new UserEffectStartEvent<>(ownerUser, new BeanEffect(bonusBean, null)).callEvent();
        }

        new UserEffectStartEvent<>(user, token).callEvent();
    }

}
